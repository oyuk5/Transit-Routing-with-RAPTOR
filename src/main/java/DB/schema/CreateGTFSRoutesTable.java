package DB.schema;

public class CreateGTFSRoutesTable extends AbstractTableCreator {
    @Override
    protected String createSQL() {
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
        return createRoutesTable;
    }
}
