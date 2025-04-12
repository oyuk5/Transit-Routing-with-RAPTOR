package DB;

import java.io.BufferedReader;
import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class DBFillTables {

    private final int batchSize = 5000;

    public void fillTable(Connection conn, String tableName, BufferedReader br) {
        PreparedStatement pstmt = null;

        try {
            String headerLine = br.readLine();

            String[] csvHeadersArray = headerLine.split(",");
            ArrayList<String> csvHeaders = new ArrayList<>();
            for (String header : csvHeadersArray) {
                csvHeaders.add(cleanColumnName(header));
            }
            csvHeaders.set(0, csvHeaders.get(0).substring(1));

            ArrayList<String> columnsInTable = getTableColumns(conn, tableName);

            // Find the corresponding columns in the table
            ArrayList<Integer> columnMapping = createColumnMapping(csvHeaders, columnsInTable);

            if (columnMapping.isEmpty()) {
                System.out.println("No corresponding columns found for table " + tableName);
                return;
            }

            // Off auto-commit for batch processing
            conn.setAutoCommit(false);

            pstmt = prepareStatement(conn, tableName, columnMapping, columnsInTable);

            String line;
            int rowCount = 0;
            int totalRows = 0;

            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty()) {
                    continue;
                }
                // Break the line into values and prepare for insertion
                String[] values = line.split(",", -1);
                setStatementParameters(pstmt, values, columnMapping);

                pstmt.addBatch();
                rowCount++;

                // Execute batch if the batch size is reached
                if (rowCount >= batchSize) {
                    pstmt.executeBatch();
                    conn.commit();
                    totalRows += rowCount;
                    rowCount = 0;
                }
            }
            pstmt.executeBatch();
            conn.commit();

        } catch (Exception e) {
            System.err.println("Error occured while filling table" + tableName);
            e.printStackTrace();

            // Rollback in case of error
            try {
                if (conn != null) {
                    conn.rollback();
                }
            } catch (Exception rollbackEx) {
                System.err.println("Error in transaction rollback " + rollbackEx.getMessage());
            }
        } finally {
            // Closing PreparedStatement
            try {
                pstmt.close();
            } catch (Exception ex) {
                System.err.println("Error in closing PreparedStatement: " + ex.getMessage());
            }
        }
    }

    private String cleanColumnName(String input) {
        if (input == null) {
            return "";
        }

        return input
                .replace("?", "")
                .replace("\"", "")
                .replace("'", "")
                .trim();
    }

    private ArrayList<String> getTableColumns(Connection conn, String tableName) throws Exception {
        ArrayList<String> columns = new ArrayList<>();
        DatabaseMetaData metaData = conn.getMetaData();
        try (ResultSet rs = metaData.getColumns(null, null, tableName, null)) {
            while (rs.next()) {
                columns.add(rs.getString("COLUMN_NAME"));
            }
        }
        return columns;
    }

    private ArrayList<Integer> createColumnMapping(List<String> csvHeaders, List<String> tableColumns) {
        ArrayList<Integer> columnMapping = new ArrayList<>();
        for (String tableColumn : tableColumns) {
            for (int i = 0; i < csvHeaders.size(); i++) {
                if (tableColumn.equalsIgnoreCase(csvHeaders.get(i))) {
                    columnMapping.add(i);
                    break;
                }
            }
        }
        return columnMapping;
    }

    private PreparedStatement prepareStatement(Connection conn, String tableName,
            ArrayList<Integer> columnMapping,
            List<String> tableColumns) throws Exception {
        StringBuilder columnsSql = new StringBuilder();
        StringBuilder valuesSql = new StringBuilder();

        for (int i = 0; i < columnMapping.size(); i++) {

            columnsSql.append(tableColumns.get(i));
            valuesSql.append("?");

            if (i < columnMapping.size() - 1) {
                columnsSql.append(", ");
                valuesSql.append(", ");
            }
        }

        String sql = String.format("INSERT OR REPLACE INTO %s (%s) VALUES (%s)",
                tableName, columnsSql, valuesSql);

        return conn.prepareStatement(sql);
    }

    private void setStatementParameters(PreparedStatement pstmt, String[] values,
            ArrayList<Integer> columnMapping) throws Exception {
        for (int i = 0; i < columnMapping.size(); i++) {
            int csvIdx = columnMapping.get(i);
            String value = values[csvIdx].trim();
            pstmt.setString(i + 1, value);

        }
    }
}
