package DB;

import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStreamReader;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Arrays;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

public class ZipToDatabase extends SQL {

    public ZipToDatabase(String zipFilePath) throws SQLException {
        GTFSDatabaseCreator gtfsDatabaseCreator = new GTFSDatabaseCreator();
        try (FileInputStream fis = new FileInputStream(zipFilePath);
                ZipInputStream zis = new ZipInputStream(fis)) {
            processZipToDB(zis);
        } catch (FileNotFoundException e) {
            System.err.println("Zip file not found: " + zipFilePath);
            e.printStackTrace();
            throw new SQLException("Error accessing zip file", e);
        } catch (IOException e) {
            System.err.println("Error processing zip file: " + zipFilePath);
            e.printStackTrace();
            throw new SQLException("Error processing zip content", e);
        }
    }

    private void processZipToDB(ZipInputStream zis) throws IOException, SQLException {
        ZipEntry entry;
        String[] dbNames = { "agency", "routes", "stops", "stop_times", "trips", "calendar" };
        DBFillTables dbFillTables = new DBFillTables();
        try (Connection conn = connect()) {
            while ((entry = zis.getNextEntry()) != null) {
                if (!entry.getName().endsWith(".txt")) {
                    continue;
                }

                // Buffer the ZIP entry content
                ByteArrayOutputStream baos = new ByteArrayOutputStream();
                byte[] buffer = new byte[1024];
                int len;
                while ((len = zis.read(buffer)) > 0) {
                    baos.write(buffer, 0, len);
                }

                // Process the buffered content
                try (ByteArrayInputStream bais = new ByteArrayInputStream(baos.toByteArray());
                        InputStreamReader isr = new InputStreamReader(bais);
                        BufferedReader br = new BufferedReader(isr)) {
                    String tableName = entry.getName().replace(".txt", "");

                    if (Arrays.asList(dbNames).contains(tableName)) {

                        dbFillTables.fillTable(conn, tableName, br);
                        System.out.println("Table " + tableName + " filled successfully.");
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            throw new SQLException("Error processing GTFS data", e);
        }
    }
}