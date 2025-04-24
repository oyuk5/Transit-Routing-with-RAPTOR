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

        String originStopId = "8262";    
        String destinationStopId = "6650"; 

        String departureTime = "04:42:00";  

        System.out.println("=== Запуск алгоритма RAPTOR ===");
        System.out.println("База данных: " + dbFilePath);
        System.out.println("Отправление: " + originStopId);
        System.out.println("Назначение: " + destinationStopId);
        System.out.println("Время отправления: " + departureTime);
        System.out.println("---------------------------------");


        RaptorAlgorithm raptor = new RaptorAlgorithm(conn);
        raptor.run(originStopId, destinationStopId, departureTime);

    }

}
