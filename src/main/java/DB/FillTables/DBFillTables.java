package DB.FillTables;

import java.io.BufferedReader;
import java.sql.PreparedStatement;
import java.util.ArrayList;
import java.util.List;

import DB.DBManager;

public class DBFillTables {
     private final DBManager dbManager;
    private final CSVHeaderProcessor csvHeaderProcessor;
    private final ColumnMapper columnMapper;
    private final PreparedStatementFactory statementFactory;
    private final CSVParser csvParser;

    public DBFillTables() {
        this.dbManager = new DBManager();
        this.csvHeaderProcessor = new CSVHeaderProcessor();
        this.columnMapper = new ColumnMapper();
        this.statementFactory = new PreparedStatementFactory();
        this.csvParser = new CSVParser();
    }

    private final int batchSize = 5000;

    public void fillTable( String tableName, BufferedReader br) {

        try {
            List<String> csvHeaders = new ArrayList<>();
            csvHeaders = csvHeaderProcessor.getHeaders(br);

            ArrayList<String> columnsInTable = dbManager.getTableColumns(tableName);
            ArrayList<Integer> columnMapping = columnMapper.mapColumns(csvHeaders, columnsInTable);


            if (columnMapping.isEmpty()) {
                System.out.println("No corresponding columns found for table " + tableName);
                return;
            }
           

            PreparedStatement pstmt = statementFactory.createInsertStatement(tableName, columnsInTable);
            processRows(br, pstmt, columnMapping);
            

             } catch (Exception e) {
            e.printStackTrace();
        }
        }
    
    private void processRows(BufferedReader reader, PreparedStatement pstmt, List<Integer> columnMapping) throws Exception {
        String line;
        int rowCount = 0;

        while ((line = reader.readLine()) != null) {
            if (line.trim().isEmpty()) continue;

            String[] values = csvParser.splitLine(line); 
            for (int i = 0; i < columnMapping.size(); i++) {
                pstmt.setString(i + 1, values[columnMapping.get(i)].trim());
            }
            pstmt.addBatch();

            rowCount++;
            if (rowCount >= batchSize) {
                pstmt.executeBatch();
                rowCount = 0;
            }
        }
        pstmt.executeBatch();
    }

    
}
