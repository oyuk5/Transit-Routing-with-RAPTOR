package DB;

import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Arrays;
import java.util.logging.Logger;
import java.util.logging.Level;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

public class ZipToDatabase extends SQL {
    private static final Logger LOGGER = Logger.getLogger(ZipToDatabase.class.getName());
    private int totalTablesProcessed = 0;
    private int successfulTablesProcessed = 0;

    public ZipToDatabase(String zipFilePath) throws SQLException {
        LOGGER.info("Starting GTFS data import from: " + zipFilePath);
        GTFSDatabaseCreator gtfsDatabaseCreator = new GTFSDatabaseCreator();
        
        try (FileInputStream fis = new FileInputStream(zipFilePath);
             ZipInputStream zis = new ZipInputStream(fis)) {
            processZipToDB(zis);
            LOGGER.info(String.format("GTFS import completed. Processed %d/%d tables successfully.", 
                                    successfulTablesProcessed, totalTablesProcessed));
        } catch (FileNotFoundException e) {
            String errorMsg = "GTFS zip file not found: " + zipFilePath;
            LOGGER.severe(errorMsg);
            throw new SQLException(errorMsg, e);
        } catch (IOException e) {
            String errorMsg = "Error processing GTFS zip file: " + zipFilePath;
            LOGGER.severe(errorMsg);
            throw new SQLException(errorMsg, e);
        }
    }

    private void processZipToDB(ZipInputStream zis) throws IOException, SQLException {
        ZipEntry entry;
        String[] requiredTables = {"agency", "routes", "stops", "stop_times", "trips", "calendar", "shapes"};
        DBFillTables dbFillTables = new DBFillTables();
        Connection conn = null;
        
        try {
            conn = connect();
            conn.setAutoCommit(false); // Start transaction management
            LOGGER.info("Database connection established successfully");
            
            while ((entry = zis.getNextEntry()) != null) {
                String entryName = entry.getName();
                if (!entryName.endsWith(".txt")) {
                    LOGGER.fine("Skipping non-txt file: " + entryName);
                    continue;
                }

                totalTablesProcessed++;
                LOGGER.info("Processing GTFS file: " + entryName);

                // Buffer the ZIP entry content
                ByteArrayOutputStream baos = new ByteArrayOutputStream();
                byte[] buffer = new byte[4096]; // Increased buffer size for better performance
                int len;
                while ((len = zis.read(buffer)) > 0) {
                    baos.write(buffer, 0, len);
                }

                // Process the buffered content
                try (ByteArrayInputStream bais = new ByteArrayInputStream(baos.toByteArray());
                     InputStreamReader isr = new InputStreamReader(bais, StandardCharsets.UTF_8);
                     BufferedReader br = new BufferedReader(isr)) {
                    
                    String tableName = entryName.replace(".txt", "");
                    if (Arrays.asList(requiredTables).contains(tableName)) {
                        try {
                            dbFillTables.fillTable(conn, tableName, br);
                            successfulTablesProcessed++;
                            LOGGER.info("Successfully filled table: " + tableName);
                        } catch (Exception e) {
                            LOGGER.log(Level.SEVERE, "Error filling table " + tableName, e);
                            if (conn != null) {
                                try {
                                    conn.rollback();
                                } catch (SQLException rollbackEx) {
                                    LOGGER.severe("Failed to rollback transaction: " + rollbackEx.getMessage());
                                }
                            }
                            throw new SQLException("Error filling table " + tableName, e);
                        }
                    } else {
                        LOGGER.warning("Skipping non-required table: " + tableName);
                    }
                }
            }
            
            // Verify all required tables were processed
            verifyRequiredTables(conn, requiredTables);
            
            // If we got here, commit the transaction
            if (conn != null) {
                conn.commit();
                LOGGER.info("Successfully committed all GTFS data to database");
            }
            //modyfing to fix going back in time
            if(conn != null){
                InitialModifications mod = new InitialModifications(conn);
                mod.modifyGTFS();
                LOGGER.info("Successfully modified some data to database");
            }
            
        } catch (Exception e) {
            LOGGER.severe("Critical error during GTFS data processing: " + e.getMessage());
            if (conn != null) {
                try {
                    conn.rollback();
                    LOGGER.info("Successfully rolled back failed transaction");
                } catch (SQLException rollbackEx) {
                    LOGGER.severe("Failed to rollback transaction: " + rollbackEx.getMessage());
                }
            }
            throw new SQLException("Failed to process GTFS data", e);
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                    LOGGER.info("Database connection closed");
                } catch (SQLException e) {
                    LOGGER.warning("Error closing database connection: " + e.getMessage());
                }
            }
        }

        
    }

    private void verifyRequiredTables(Connection conn, String[] requiredTables) throws SQLException {
        LOGGER.info("Verifying required tables...");
        for (String table : requiredTables) {
            try {
                long count = getTableRowCount(conn, table);
                LOGGER.info(String.format("Table %s contains %d rows", table, count));
                if (count == 0) {
                    LOGGER.warning("Warning: Table " + table + " is empty");
                }
            } catch (SQLException e) {
                LOGGER.severe("Failed to verify table: " + table);
                throw e;
            }
        }
    }

    private long getTableRowCount(Connection conn, String tableName) throws SQLException {
        try (var stmt = conn.prepareStatement("SELECT COUNT(*) FROM " + tableName);
             var rs = stmt.executeQuery()) {
            return rs.next() ? rs.getLong(1) : 0;
        }
    }
}