package DB.schema;

public class CreateGTFSTripsTable extends AbstractTableCreator {
    @Override
    protected String createSQL() {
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
        return createTripsTable;
    }
}
