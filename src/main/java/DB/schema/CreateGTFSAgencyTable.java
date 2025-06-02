package DB.schema;

public class CreateGTFSAgencyTable extends AbstractTableCreator {
    @Override
    protected String createSQL(){
        String createAgencyTable = """
                    CREATE TABLE IF NOT EXISTS agency (
                        agency_id TEXT PRIMARY KEY,
                        agency_name TEXT NOT NULL,
                        agency_timezone TEXT NOT NULL,
                        agency_lang TEXT
                    );
                """;
        return createAgencyTable;
    }
}
