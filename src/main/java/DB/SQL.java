package DB;

import java.io.File;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;

public class SQL{
    private final String DB_URL = "jdbc:sqlite:DataBases" + File.separator + "gtfs.db";
    protected Connection connect() throws Exception {
        return DriverManager.getConnection(DB_URL);
    }
    protected void executeSQL(Connection conn, String sql) throws Exception {
    try (Statement stmt = conn.createStatement()) {
        stmt.execute(sql);
        }
    }
}
