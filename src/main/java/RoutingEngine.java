import java.io.EOFException;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.util.Map;

import com.leastfixedpoint.json.JSONReader;
import com.leastfixedpoint.json.JSONSyntaxError; // Replace 'your.package.name' with the actual package name of ZipToDatabase
import com.leastfixedpoint.json.JSONWriter; // Replace 'your.package.name' with the actual package name of FindTrips

import DB.DBManager;
import DB.ZipToDatabase;
import Trips.FindTrips; 

public class RoutingEngine {
    private JSONReader requestReader =
        new JSONReader(new InputStreamReader(System.in));
    private JSONWriter<OutputStreamWriter> responseWriter =
        new JSONWriter<>(new OutputStreamWriter(System.out));

    public static void main(String[] args) throws Exception {
        ZipToDatabase zipToDatabase = new ZipToDatabase("gtfs.zip");
        FindTrips findTrips = new FindTrips();
        findTrips.example();
        //lastFunctionToDeleteTableValues();
        //new RoutingEngine().run();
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