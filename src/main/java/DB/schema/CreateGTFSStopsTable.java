package DB.schema;

public class CreateGTFSStopsTable extends AbstractTableCreator {
    @Override
    protected String createSQL() {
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
        return createStopsTable;
    }
}
