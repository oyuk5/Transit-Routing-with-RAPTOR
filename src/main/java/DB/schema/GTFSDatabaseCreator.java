package DB.schema;

import java.util.List;

import DB.SQL;

public class GTFSDatabaseCreator extends SQL {
    private SQL sql;

    public GTFSDatabaseCreator() {
        this.sql = new SQL();
    }


public void createAllTables() throws Exception {
        List<AbstractTableCreator> tableCreators = List.of(
            (AbstractTableCreator) new CreateGTFSAgencyTable(),
            (AbstractTableCreator) new CreateGTFSRoutesTable(),
            (AbstractTableCreator) new CreateGTFSStopsTable(),
            (AbstractTableCreator) new CreateGTFSStopTimesTable(),
            (AbstractTableCreator) new CreateGTFSTripsTable(),
            (AbstractTableCreator) new CreateGTFSCalendarTable(),
            (AbstractTableCreator) new CreateGTFSShapesTable(),
            (AbstractTableCreator) new CreateGTFSTransfersTable()           
        );

        for (AbstractTableCreator creator : tableCreators) {
            creator.executeCreation(sql);
        }
    }
}
