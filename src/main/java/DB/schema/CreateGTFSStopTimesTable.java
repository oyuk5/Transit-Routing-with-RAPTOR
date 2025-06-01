package DB.schema;

public class CreateGTFSStopTimesTable extends AbstractTableCreator {
    @Override
    protected String createSQL(){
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
        return createStopTimesTable;
    }
}
