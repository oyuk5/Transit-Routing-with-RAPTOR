package DB;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;

public class DBManager extends SQL {

    protected ArrayList<String> getTableNames(Connection conn) throws Exception {
        ArrayList<String> tableNames = new ArrayList<>();
        Statement stmt = conn.createStatement();
        ResultSet rs = stmt.executeQuery("SELECT name FROM sqlite_master WHERE type='table'");
        while (rs.next()) {
            String tableName = rs.getString("name");
            tableNames.add(tableName);
        }
        rs.close();
        stmt.close();
        return tableNames;
    }

    protected ArrayList<String> getTableColumns(Connection conn, String tableName) throws Exception {
        ArrayList<String> columns = new ArrayList<>();
        Statement stmt = conn.createStatement();
        ResultSet rs = stmt.executeQuery("PRAGMA table_info(" + tableName + ")");
        while (rs.next()) {
            columns.add(rs.getString("name"));
        }
        rs.close();
        stmt.close();
        return columns;
    }

    protected void clearTable(Connection conn, String tableName) throws Exception {
        String sql = "DELETE FROM " + tableName;
        Statement stmt = conn.createStatement();
        int rowsDeleted = stmt.executeUpdate(sql);
        stmt.close();
    }

    public void clearDataInAllTables(Connection conn) throws Exception {
        ArrayList<String> tableNames = getTableNames(conn);
        for (String tableName : tableNames) {
            clearTable(conn, tableName);
        }
    }
    protected void dropTable(Connection conn, String tableName) throws Exception {
        String sql = "DROP TABLE " + tableName;
        Statement stmt = conn.createStatement();
        int rowsDeleted = stmt.executeUpdate(sql);
        stmt.close();
    }

    public void dropDataInAllTables(Connection conn) throws Exception {
        ArrayList<String> tableNames = getTableNames(conn);
        for (String tableName : tableNames) {
            dropTable(conn, tableName);
        }
    }

}
