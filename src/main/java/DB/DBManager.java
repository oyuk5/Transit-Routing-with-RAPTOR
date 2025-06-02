package DB;

import java.sql.ResultSet;
import java.util.ArrayList;

import DB.schema.GTFSDatabaseCreator;

public class DBManager {
    private SQL sql;
    private  GTFSDatabaseCreator gtfsDatabaseCreator;

    public DBManager() {
        sql = new SQL();
        gtfsDatabaseCreator = new GTFSDatabaseCreator();
        try {
            gtfsDatabaseCreator.createAllTables();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public ArrayList<String> getTableNames() throws Exception {
        ArrayList<String> tableNames = new ArrayList<>();
        String querry = "SELECT name FROM sqlite_master WHERE type='table'";
        ResultSet rs = sql.getResultSet(querry);
        while (rs.next()) {
            String tableName = rs.getString("name");
            tableNames.add(tableName);
        }
        rs.close();
        return tableNames;
    }

    public ArrayList<String> getTableColumns(String tableName) throws Exception {
        ArrayList<String> columns = new ArrayList<>();
        String querry = "PRAGMA table_info(" + tableName + ")";
        ResultSet rs = sql.getResultSet(querry);
        while (rs.next()) {
            columns.add(rs.getString("name"));
        }
        rs.close();
        return columns;
    }

    protected void clearTable(String tableName) throws Exception {
        String querry = "DELETE FROM " + tableName;
        sql.executeSQL(querry);
    }

    public void clearDataInAllTables() throws Exception {
        ArrayList<String> tableNames = getTableNames();
        for (String tableName : tableNames) {
            clearTable(tableName);
        }
    }

    protected void dropTable(String tableName) throws Exception {
        String querry = "DROP TABLE " + tableName;
        sql.executeSQL(querry);
    }

    public void dropAllTables() throws Exception {
        ArrayList<String> tableNames = getTableNames();
        for (String tableName : tableNames) {
            dropTable(tableName);
        }
    }

}
