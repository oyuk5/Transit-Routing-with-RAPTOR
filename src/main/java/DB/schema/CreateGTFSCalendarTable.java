package DB.schema;

public class CreateGTFSCalendarTable extends AbstractTableCreator{
    @Override
    protected String createSQL() {
        String createCalendarTable = """
                    CREATE TABLE IF NOT EXISTS calendar (
                        service_id TEXT PRIMARY KEY,
                        monday INTEGER,
                        tuesday INTEGER,
                        wednesday INTEGER,
                        thursday INTEGER,
                        friday INTEGER,
                        saturday INTEGER,
                        sunday INTEGER,
                        start_date TEXT,
                        end_date TEXT
                    );
                """;
        return createCalendarTable;
    }
}
