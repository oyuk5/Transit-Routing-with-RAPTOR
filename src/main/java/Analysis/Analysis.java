package Analysis;

import java.security.KeyStore.Entry;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;

import Analysis.RandomPoint.NormalRandomStrategy;
import Analysis.RandomPoint.PointStrategy;
import Analysis.RandomPoint.UniformRandomStrategy;
import Analysis.RandomPoint.UniformStopStrategy;
import DB.DBManager;
import DB.ProcessZip.ZipToDatabase;
import Models.Coordinates;
import Models.Stop;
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
        List<Stop> stoplist;

        try {
            minPoint = database.getMinimumCoordinates();
            maxPoint = database.getMaximumCoordinates();
            stoplist = database.getStops();
            
        } catch (Exception e) {
            System.err.println("Minimum and maximum point not found");
            return;
        }
        System.err.println("Minimum and maximum points found");

        int n = 100000;
        //changeable aspect
        RaptorAlgorithm.setMultithreadingEnabled(true);
        HashMap<String, Integer> total = new HashMap<>();
        PointStrategy strategy1 = new UniformStopStrategy(stoplist);
        HashMap<String, Integer> stop =  an.run(algorithm, strategy1, n);
        PointStrategy strategy2 = new UniformRandomStrategy(minPoint, maxPoint);
        HashMap<String, Integer> uniform =  an.run(algorithm, strategy2, n);
        PointStrategy strategy3 = new NormalRandomStrategy(minPoint, maxPoint);
        HashMap<String, Integer> normal =  an.run(algorithm, strategy3, n);

        

        System.out.println("\nStop as random coordinates\n");
        printCount(stop);
        System.out.println("\nUniform as random coordinates\n");
        printCount(uniform);
        System.out.println("\nNormal as random coordinates\n");
        printCount(normal);

        for(String id : stop.keySet()){
            int st = stop.get(id);
            int unu = uniform.get(id);
            int nor= normal.get(id);
            total.put(id, st+unu+nor);
        }

        System.out.println("\nTotal\n");
        printCount(total);
        
        
    }

    public HashMap<String, Integer> run(RaptorBuild algorithm, PointStrategy strategy, int n){
        
        AnalysisDatabaseAdapter database = new AnalysisDatabaseAdapter();
        Model model = new Model(algorithm, strategy, database);
        HashMap<String, Integer> result = model.countStopUsage(n);
        return result;
    }
    public static void  printCount(HashMap<String, Integer> result){
        Map<String, Integer> sortedMap = result.entrySet()
            .stream()
            .sorted(Map.Entry.comparingByValue()) // Use .reversed() for descending
            .collect(
                LinkedHashMap::new,
                (m, e) -> m.put(e.getKey(), e.getValue()),
                LinkedHashMap::putAll
            );
        for (String stopId : sortedMap.keySet()) {    
            System.out.println("StopId: " + stopId + ", usage count: " + result.get(stopId));
        }
    }

}
