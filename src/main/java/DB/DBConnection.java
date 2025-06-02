package DB;

import java.io.File;
import java.sql.Connection;
import java.sql.DriverManager;

public class DBConnection {
    private final String DB_URL = "jdbc:sqlite:DataBases" + File.separator + "gtfs.db";
    private static DBConnection instance;
    private Connection connection;

    private DBConnection() {
        try {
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
