package GUI.MainPanels;

import DB.ZipToDatabase;

import java.sql.SQLException;

public class StartGUI {
    public static void main(String[] args) throws SQLException {
        MapWindow mapWindow = new MapWindow();
        mapWindow.initGUI();
    }
}
