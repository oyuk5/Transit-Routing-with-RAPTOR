package DB.ProcessZip;

import java.io.BufferedReader;
import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;

import DB.FillTables.DBFillTables;

public class GTFSTableProcessor  {
    private final ArrayList<String> requiredTables;
    private final DBFillTables dbFillTables;
    private int totalProcessed = 0;
    private int successfulProcessed = 0;

    public GTFSTableProcessor(ArrayList<String> requiredTables) {
        this.requiredTables = requiredTables;
        this.dbFillTables = new DBFillTables();
    }
    
    public synchronized void process(String entryName, BufferedReader reader) throws IOException, SQLException {
        String tableName = entryName.replace(".txt", "");
        totalProcessed++;
        
        System.out.println("Processing file: " + entryName + " -> table: " + tableName);
        
        if (requiredTables.contains(tableName)) {
            System.out.println("Table " + tableName + " found in required tables, processing...");
            try {
                dbFillTables.fillTable(tableName, reader);
                successfulProcessed++;
                System.out.println("✅ Successfully processed table: " + tableName);
            } catch (Exception e) {
                System.err.println("❌ ERROR processing table " + tableName + ": " + e.getMessage());
                e.printStackTrace();
                
                if (isOptionalTable(tableName)) {
                    System.err.println("⚠️  Table " + tableName + " is optional, continuing...");
                } else {
                    throw e;
                }
            }
        } else {
            System.out.println("⏭️  Skipping table " + tableName + " (not in required tables)");
            System.out.println("Required tables: " + requiredTables);
        }
    }
    
    /**
     * Check if a table is optional in GTFS specification
     */
    private boolean isOptionalTable(String tableName) {
        return tableName.equals("shapes") || 
               tableName.equals("transfers") || 
               tableName.equals("calendar_dates") ||
               tableName.equals("fare_attributes") ||
               tableName.equals("fare_rules") ||
               tableName.equals("frequencies");
    }

    public synchronized int getTotalProcessed() {
        return totalProcessed;
    }

    public synchronized int getSuccessfulProcessed() {
        return successfulProcessed;
    }
}