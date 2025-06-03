package Analysis;

import java.security.KeyStore.Entry;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.PriorityQueue;

import DB.ProcessZip.ZipToDatabase;
import Models.Coordinates;
import RoutingAlgorithm.RaptorBuild;
import RoutingAlgorithm.Raptor.RaptorAlgorithm;

public class Analysis {

    private static final String zipFilePath = "gtfs.zip";

    private static Model model;
    private static Coordinates minPoint, maxPoint;
    private static AnalysisDatabaseAdapter database;
    private static RaptorBuild algorithm;
    private static RandomPointStrategy strategy;


    private static void load(){
        try {
            ZipToDatabase zipToDatabase = new ZipToDatabase(zipFilePath);
            algorithm = new RaptorBuild();
        } catch (Exception e) {
            System.err.println("Problem loading datatbase");
            return;
        }
        System.err.println("Database loaded succesfully");
    }
    
    public static void main(String[] args) {
        
        load();
        try {
            algorithm = new RaptorBuild();
        } catch (Exception e) {
            System.err.println("Transit data not build");
            return;
        }
        System.err.println("Transit data built");

        database = new AnalysisDatabaseAdapter();

        try {
            minPoint = database.getMinimumCoordinates();
            maxPoint = database.getMaximumCoordinates();
        } catch (Exception e) {
            System.err.println("Minimum and maximum point not found");
            return;
        }
        System.err.println("Minimum and maximum points found");


        //changeable aspect
        strategy = new NormalRandomStrategy(minPoint, maxPoint);
        int n = 100;

        model = new Model(algorithm, strategy, database);
        HashMap<String, Integer> result = model.countStopUsage(n);
        
        Map<String, Integer> sortedMap = result.entrySet()
            .stream()
            .sorted(Map.Entry.comparingByValue()) // Use .reversed() for descending
            .collect(
                LinkedHashMap::new,
                (m, e) -> m.put(e.getKey(), e.getValue()),
                LinkedHashMap::putAll
            );
        for (String stopId : sortedMap.keySet()) {    
            System.err.println("StopId: " + stopId + ", usage count: " + result.get(stopId));
        }
    }

}
