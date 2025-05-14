package DB;

import java.io.File;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;
import java.util.Map;

public class SQL{
    private String DB_URL;

    public SQL(){
        Map<String, String> env = System.getenv();
        String url = env.get("ROUTING_ENGINE_STORAGE_DIRECTORY");
        if(url == null){
            url = "DataBases/";
        }
        System.err.println("Connected to " + url);
        DB_URL = "jdbc:sqlite:" + url + "gtfs.db";
    }


    public Connection connect() throws Exception {
        return DriverManager.getConnection(DB_URL);
    }
    protected void executeSQL(Connection conn, String sql) throws Exception {
    try (Statement stmt = conn.createStatement()) {
        stmt.execute(sql);
        }
    }
}
