package DB.schema;
import DB.SQL;

public abstract class AbstractTableCreator {

    protected abstract String createSQL();

    public void executeCreation(SQL sql) throws Exception {
        String sqlQuery = createSQL();
        sql.executeSQL(sqlQuery);
    }
}
