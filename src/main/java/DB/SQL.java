package DB;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Map;

public class SQL {
    protected Connection conn;

    public SQL() {
        DBConnection dbConnection = DBConnection.getInstance();
        this.conn = dbConnection.getConnection();
    }

    public Connection getConnection() {
        return conn;
    }

    public void executeSQL(String sql) throws SQLException {
        try (Statement stmt = conn.createStatement()) {
            stmt.execute(sql);
        }
    }

    public ResultSet getResultSet(String sql) throws SQLException {
        Statement stmt = conn.createStatement();
        return stmt.executeQuery(sql);
    }

    public PreparedStatement getPreparedSQL(String sql) throws SQLException {
        return conn.prepareStatement(sql);
    }

    public ResultSet getPreparedResultSet(String sql) throws SQLException {
        PreparedStatement pstmt = conn.prepareStatement(sql);
        return pstmt.executeQuery();
    }
}