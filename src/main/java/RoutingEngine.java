import java.io.EOFException;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.math.BigDecimal;
import java.util.Map;

import com.leastfixedpoint.json.JSONReader;
import com.leastfixedpoint.json.JSONSyntaxError;
import com.leastfixedpoint.json.JSONWriter; 

import DB.DBManager;
import DB.ZipToDatabase;
import Trips.FindTrips;
import models.Coordinates; 
import models.RouteInfo;
import models.RouteResult;
import models.RouteStepRide;
import models.RouteStepWalk;

public class RoutingEngine {
    private JSONReader requestReader =
        new JSONReader(new InputStreamReader(System.in));
    private JSONWriter<OutputStreamWriter> responseWriter =
        new JSONWriter<>(new OutputStreamWriter(System.out));

    public static void main(String[] args) throws Exception {
        //lastFunctionToDeleteTableValues();
        //ZipToDatabase zipToDatabase = new ZipToDatabase("netherlands.zip");
        lastFunctionToDeleteTableValues();
        new RoutingEngine().run(); 
    }  

    public void run() throws IOException {
        System.err.println("Starting");
        while (true) {
            Object json;
            try {
                json = requestReader.read();
            } catch (JSONSyntaxError e) {
                sendError("Bad JSON input");
                break;
            } catch (EOFException e) {
                System.err.println("End of input detected");
                break;
            }

            if (json instanceof Map<?,?>) {
                Map<?,?> request = (Map<?,?>) json;
                if (request.containsKey("ping")) {
                    sendOk(Map.of("pong", request.get("ping")));
                    continue;
                }
                if(request.containsKey("load")) {
                    String zipFilePath = (String) request.get("load");
                    try {
                        DBManager db = new DBManager();
                        db.clearDataInAllTables(db.connect());
                        ZipToDatabase zipToDatabase = new ZipToDatabase(zipFilePath);
                        sendOk("loaded");
                    } catch (Exception e) {
                        sendError("Failed to load zip file: " + e.getMessage());
                    }
                    continue;
                }
                if(request.containsKey("routeFrom")&&request.containsKey("to")&&request.containsKey("startingAt")) {
                    Map<String, BigDecimal> source, destination;
                    Coordinates sourcePoint, destinationPoint;
                    String startTime;
                    try {
                        source = (Map) request.get("routeFrom");
                        sourcePoint = new Coordinates(source.get("lat").doubleValue(), source.get("lon").doubleValue());
                        destination = (Map) request.get("to");
                        destinationPoint = new Coordinates(destination.get("lat").doubleValue(), destination.get("lon").doubleValue());
                        startTime = (String) request.get("startingAt");
                    } catch (Exception e) {
                        sendError("Trip is entered not according to manual:" + e.getMessage());
                        continue;
                    }
                    try {
                        //Run algorithm
                        //RouteResult routeResult = algorithm.run(sourcePoint, destinationPoint, startTime);
                        FindTrips findTrips = new FindTrips();
                        
                        RouteResult routeResult = findTrips.run(sourcePoint, destinationPoint, startTime);
                        /*
                        //Example of a route result for testing purposes 
                        RouteResult routeResult = new RouteResult();
                        routeResult.addRouteStep(new RouteStepWalk(new Coordinates(3, 3), 1, "08:30"));
                        routeResult.addRouteStep(new RouteStepRide(new Coordinates(2, 2), 6, "08:35", "Hoofdstraat", new RouteInfo("My Bus Company", "5", "Bus Number 5", "Naar Hoofdstraat")));
                        */
                        sendOk(routeResult.toJSON());
                        continue;
                    } catch (Exception e) {
                        sendError("Something went wrong: " + e.getMessage());
                        continue;
                    }
                }


                // ... process other requests here
            }

            sendError("Bad request");
        }
    }

    private void sendOk(Object value) throws IOException {
        responseWriter.write(Map.of("ok", value));
        responseWriter.getWriter().write('\n');
        responseWriter.getWriter().flush();
    }

    private void sendError(String message) throws IOException {
        responseWriter.write(Map.of("error", message));
        responseWriter.getWriter().write('\n');
        responseWriter.getWriter().flush();
    }

    private static void lastFunctionToDeleteTableValues() throws Exception {
        DBManager dbManager = new DBManager();
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            try {
                dbManager.clearDataInAllTables(dbManager.connect());
            } catch (Exception e) {
                e.printStackTrace();
            }
        }));
    }
}