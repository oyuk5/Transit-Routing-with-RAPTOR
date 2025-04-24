package Trips;

import java.sql.Connection;

import DB.DBManager;

public class FindTrips{
    private DBManager dbManager = new DBManager();


    public void example() throws Exception {
        Connection conn;
        try {
            
            conn = dbManager.connect();
        } catch (Exception e){
            throw new RuntimeException(e);
        }
        String dbFilePath = "DataBases\\gtfs.db"; 

        String originStopId = "10539";    
        String destinationStopId = "6650"; 

        String departureTime = "04:42:00";  


        RaptorAlgorithm raptor = new RaptorAlgorithm(conn);
        raptor.run(originStopId, destinationStopId, departureTime);

    }

}
