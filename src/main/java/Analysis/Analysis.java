package Analysis;

import java.security.KeyStore.Entry;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.PriorityQueue;

import DB.DBManager;
import DB.ProcessZip.ZipToDatabase;
import Models.Coordinates;
import RoutingAlgorithm.RaptorBuild;
import RoutingAlgorithm.Raptor.RaptorAlgorithm;

public class Analysis {

    private static final String zipFilePath = "gtfs.zip";

    private static RaptorBuild load(){
        RaptorBuild algorithm;
        try {
            DBManager db = new DBManager();
            db.clearDataInAllTables();
            ZipToDatabase zipToDatabase = new ZipToDatabase(zipFilePath);
            algorithm = new RaptorBuild();
        } catch (Exception e) {
            System.err.println("Problem loading datatbase");
            return null;
        }
        System.err.println("Database loaded succesfully");
        return algorithm;
    }
    
    public static void main(String[] args) {
        
        RaptorBuild algorithm = load();
        System.err.println("Transit data built");
        Analysis an = new Analysis();
        AnalysisDatabaseAdapter database = new AnalysisDatabaseAdapter();
        Coordinates minPoint, maxPoint;

        try {
            minPoint = database.getMinimumCoordinates();
            maxPoint = database.getMaximumCoordinates();
        } catch (Exception e) {
            System.err.println("Minimum and maximum point not found");
            return;
        }
        System.err.println("Minimum and maximum points found");


        //changeable aspect
        RandomPointStrategy strategy = new NormalRandomStrategy(minPoint, maxPoint);
        an.run(algorithm, strategy, 10000);
    }

    public void run(RaptorBuild algorithm, RandomPointStrategy strategy, int n){
        
        AnalysisDatabaseAdapter database = new AnalysisDatabaseAdapter();
        Model model = new Model(algorithm, strategy, database);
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
