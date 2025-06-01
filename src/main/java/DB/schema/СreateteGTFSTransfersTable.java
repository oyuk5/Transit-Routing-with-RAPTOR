package DB.schema;

public class СreateteGTFSTransfersTable extends AbstractTableCreator{
    @Override
    protected String createSQL() {
        String createTransfersTable = """
                    CREATE TABLE IF NOT EXISTS transfers (
                        stop_id_start NOT NULL,
                        stop_id_end TEXT NOT NULL,
                        transfer_time DOUBLE,
                        FOREIGN KEY (stop_id_start) REFERENCES stops(stop_id)
                    );
                """;
        return createTransfersTable;
    }
}
