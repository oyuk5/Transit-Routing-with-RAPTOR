package DB.schema;

public class CreateGTFSCalendarTable extends AbstractTableCreator{
    @Override
    protected String createSQL() {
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
        return createCalendarTable;
    }
}
