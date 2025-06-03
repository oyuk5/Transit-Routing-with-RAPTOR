package DB;

import java.io.File;
import java.sql.Connection;
import java.sql.DriverManager;
import java.util.Map;

public class DBConnection {
    private String DB_URL;
    private static DBConnection instance;
    private Connection connection;

    private DBConnection() {
        try {
            Map<String, String> env = System.getenv();
            String url = env.get("ROUTING_ENGINE_STORAGE_DIRECTORY");
            if(url == null){
                url = "DataBases/";
            }
            System.err.println("Connected to " + url);
            DB_URL = "jdbc:sqlite:" + url + "gtfs.db";
            connection = DriverManager.getConnection(DB_URL);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static DBConnection getInstance() {
        if (instance == null) {
            instance = new DBConnection();
        }
        return instance;
    }

    public Connection getConnection() {
        return connection;
    }

}
