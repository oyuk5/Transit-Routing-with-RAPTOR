package DB.schema;

public class СreateteGTFSShapesTable extends AbstractTableCreator{
    @Override
    protected String createSQL() {
        String createShapesTable = """
                    CREATE TABLE IF NOT EXISTS shapes (
                        shape_id TEXT NOT NULL,
                        shape_pt_lat REAL NOT NULL,
                        shape_pt_lon REAL NOT NULL,
                        shape_pt_sequence INTEGER NOT NULL,
                        PRIMARY KEY (shape_id, shape_pt_sequence)
                    );
                """;
        return createShapesTable;
    }
}
