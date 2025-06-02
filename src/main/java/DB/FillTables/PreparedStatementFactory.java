package DB.FillTables;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.util.List;

import DB.DBConnection;

public class PreparedStatementFactory {
    private final Connection conn;

    public PreparedStatementFactory() {
        DBConnection dbConnection = DBConnection.getInstance();
        this.conn = dbConnection.getConnection(); 
    }
    
    public PreparedStatement createInsertStatement(String tableName, List<String> columns) throws Exception {
        StringBuilder columnsSql = new StringBuilder();
        StringBuilder valuesSql = new StringBuilder();

        for (int i = 0; i < columns.size(); i++) {
            columnsSql.append(columns.get(i));
            valuesSql.append("?");
            if (i < columns.size() - 1) {
                columnsSql.append(", ");
                valuesSql.append(", ");
            }
        }

        String sql = String.format("INSERT OR REPLACE INTO %s (%s) VALUES (%s)", tableName, columnsSql, valuesSql);
        return conn.prepareStatement(sql);
    }
}
