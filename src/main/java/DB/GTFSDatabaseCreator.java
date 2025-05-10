package DB;

import java.sql.Connection;

public class GTFSDatabaseCreator extends SQL {

    public GTFSDatabaseCreator() {
        CreateDBs();
    }

    private void CreateDBs(){
        try (Connection conn = connect()) {
            if (conn != null) {
                System.out.println("Connection to SQLite has been established.");

                createGTFSAgencyTable(conn);
                createGTFSRoutesTable(conn);
                createGTFSStopsTable(conn);
                createGTFSStopTimesTable(conn);
                createGTFSTripsTable(conn);
                createGTFSCalendarTable(conn);
                createteGTFSTransfersTable(conn);
                createteGTFSShapesTable(conn);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

   
    private void createGTFSAgencyTable(Connection conn) throws Exception {
        String createAgencyTable = """
            CREATE TABLE IF NOT EXISTS agency (
                agency_id TEXT PRIMARY KEY,
                agency_name TEXT NOT NULL,
                agency_timezone TEXT NOT NULL,
                agency_lang TEXT
            );
        """;
        executeSQL(conn, createAgencyTable);
    }

    private void createGTFSRoutesTable(Connection conn) throws Exception {
        String createRoutesTable = """
            CREATE TABLE IF NOT EXISTS routes (
                route_id TEXT PRIMARY KEY,
                agency_id TEXT,
                route_short_name TEXT NOT NULL,
                route_long_name TEXT NOT NULL,
                route_desc TEXT,
                route_type INTEGER NOT NULL,
                route_url TEXT,
                route_color TEXT,
                route_text_color TEXT,
                FOREIGN KEY (agency_id) REFERENCES agency(agency_id)
            );
        """;
        executeSQL(conn, createRoutesTable);
    }

    private void createGTFSStopsTable(Connection conn) throws Exception {
        String createStopsTable = """
            CREATE TABLE IF NOT EXISTS stops (
                stop_id TEXT PRIMARY KEY,
                stop_name TEXT NOT NULL,
                stop_lat REAL NOT NULL,
                stop_lon REAL NOT NULL,
                location_type INTEGER,
                parent_station TEXT
            );
        """;
        executeSQL(conn, createStopsTable);
    }

    private void createGTFSStopTimesTable(Connection conn) throws Exception {
        String createStopTimesTable = """
            CREATE TABLE IF NOT EXISTS stop_times (
                trip_id TEXT NOT NULL,
                arrival_time TEXT NOT NULL,
                departure_time TEXT NOT NULL,
                stop_id TEXT NOT NULL,
                stop_sequence INTEGER NOT NULL,
                PRIMARY KEY (trip_id, stop_sequence),
                FOREIGN KEY (stop_id) REFERENCES stops(stop_id)
            );
        """;
        executeSQL(conn, createStopTimesTable);
    }

    private void createGTFSTripsTable(Connection conn) throws Exception {
        String createTripsTable = """
            CREATE TABLE IF NOT EXISTS trips (
                trip_id TEXT PRIMARY KEY,
                trip_headsign TEXT NOT NULL,
                route_id TEXT NOT NULL,
                service_id TEXT NOT NULL,
                shape_id TEXT NOT NULL,
                FOREIGN KEY (route_id) REFERENCES routes(route_id)
            );
        """;
        executeSQL(conn, createTripsTable);
    }

    private void createGTFSCalendarTable(Connection conn) throws Exception {
        String createCalendarTable = """
            CREATE TABLE IF NOT EXISTS calendar (
                service_id TEXT PRIMARY KEY,
                monday INTEGER NOT NULL,
                tuesday INTEGER NOT NULL,
                wednesday INTEGER NOT NULL,
                thursday INTEGER NOT NULL,
                friday INTEGER NOT NULL,
                saturday INTEGER NOT NULL,
                sunday INTEGER NOT NULL,
                start_date TEXT NOT NULL,
                end_date TEXT NOT NULL
            );
        """;
        executeSQL(conn, createCalendarTable);
        
    }
    private void createteGTFSTransfersTable(Connection conn) throws Exception {
        String createTransfersTable = """
            CREATE TABLE IF NOT EXISTS transfers (
                stop_id_start NOT NULL,
                stop_id_end TEXT NOT NULL,
                transfer_time DOUBLE,
                FOREIGN KEY (stop_id_start) REFERENCES stops(stop_id)
            );
        """;
        executeSQL(conn, createTransfersTable);
    }
    private void createteGTFSShapesTable(Connection conn) throws Exception {
        String createShapesTable = """
            CREATE TABLE IF NOT EXISTS shapes (
                shape_id TEXT NOT NULL,
                shape_pt_lat REAL NOT NULL,
                shape_pt_lon REAL NOT NULL,
                shape_pt_sequence INTEGER NOT NULL,
                PRIMARY KEY (shape_id, shape_pt_sequence)
            );
        """;
        executeSQL(conn, createShapesTable);
    }
}
