package DB.ProcessZip;

import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.zip.ZipInputStream;

import DB.DBManager;
import DB.SQL;

public class ZipToDatabase extends SQL {
    private DBManager dbManager;

    public ZipToDatabase(String zipFilePath) throws SQLException {
        this.dbManager = new DBManager();
        
        System.err.println("Starting ZIP processing: " + zipFilePath);
        
        try (FileInputStream fis = new FileInputStream(zipFilePath);
                ZipInputStream zis = new ZipInputStream(fis)) {
            processZip(zis);
        } catch (FileNotFoundException e) {
            throw new SQLException("GTFS zip file not found: " + zipFilePath, e);
        } catch (IOException e) {
            throw new SQLException("Error processing GTFS zip file: " + zipFilePath, e);
        }
    }    private void processZip(ZipInputStream zis) throws IOException, SQLException {
        
        try {
            conn.setAutoCommit(false);

            ArrayList<String> tableNames = dbManager.getTableNames();
            GTFSTableProcessor processor = new GTFSTableProcessor(tableNames);
            ZipReader zipReader = new ZipReader();

            long startTime = System.currentTimeMillis();
            zipReader.processZipEntries(zis, processor);
            long endTime = System.currentTimeMillis();
            
            System.out.println("GTFS files processed in parallel: " + (endTime - startTime) + "ms");
            System.out.println("Processed " + processor.getSuccessfulProcessed() + 
                             " out of " + processor.getTotalProcessed() + " files");
            
            conn.commit();
            System.out.println("Transaction committed successfully");
            
        } catch (Exception e) {
            System.err.println("Error during ZIP processing: " + e.getMessage());
            e.printStackTrace();
            try {
                conn.rollback();
                System.out.println("Transaction rolled back");
            } catch (SQLException rollbackEx) {
                System.err.println("Failed to rollback: " + rollbackEx.getMessage());
                e.addSuppressed(rollbackEx);
            }
            throw new SQLException("Failed to process GTFS data", e);
        } finally {
            try {
                conn.setAutoCommit(true);
            } catch (SQLException e) {
                System.err.println("Failed to reset autoCommit: " + e.getMessage());
            }
        }
    }
}