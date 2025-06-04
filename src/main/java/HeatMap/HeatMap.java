package HeatMap;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import Models.Coordinates;
import Models.Route.RouteResult;
import Models.Stop;
import RoutingAlgorithm.DataModels.TransitData;
import RoutingAlgorithm.DisplayPath.CoordinatePath;
import RoutingAlgorithm.Raptor.BaseStructures;
import RoutingAlgorithm.Raptor.RaptorAlgorithm;
import RoutingAlgorithm.Utils.FindStop;
import RoutingAlgorithm.Utils.Time.TimeUtils;

public class HeatMap {
    private TransitData transitData;
    private GridMaker gridMaker;
    private RaptorAlgorithm raptorAlgorithm;
    private CoordinatePath coordinatePath;
    private TimeUtils timeUtils;
    private FindStop findStop;
    private final int gridSize = 50; 

    public HeatMap(TransitData transitData) {
        this.transitData = transitData;
        try {
            this.gridMaker = new GridMaker();
        } catch (Exception e) {
            System.err.println("Error initializing GridMaker: " + e.getMessage());
            throw new RuntimeException("Failed to initialize HeatMap due to GridMaker error", e);
        }
        this.raptorAlgorithm = new RaptorAlgorithm(transitData);
        this.coordinatePath = new CoordinatePath();
        this.timeUtils = new TimeUtils();
        this.findStop = new FindStop(transitData);
    }

    public Map<Coordinates, Integer> generateHeatMap(Coordinates source, String departureTime) {
        List<Coordinates> gridPoints = gridMaker.generateGridPoints(gridSize);
        Map<Coordinates, Integer> heatMapData = new HashMap<>();

        departureTime += ":00";
        int startTimeSeconds = timeUtils.timeToSeconds(departureTime);

        List<Stop> startStops = transitData.stoplist;
        HashMap<Stop, Integer> startStopTimes = new HashMap<>();
        for (Stop stop : startStops) {
            int departureTimeSec = (int) (timeUtils.timeToSeconds(departureTime)
                    + findStop.CalculateWalkToStop(stop, source.getLatitude(), source.getLongitude()));
            startStopTimes.put(stop, departureTimeSec);
        }

        raptorAlgorithm.run(startStopTimes, departureTime);

        for (Coordinates destination : gridPoints) {
            int travelTime = -1;
            try {
                travelTime = calculateTravelTimeInMinutes(destination, source, startTimeSeconds);
            } catch (Exception e) {
                System.err.println("Error calculating travel time for " + destination + ": " + e.getMessage());
            }
            heatMapData.put(destination, travelTime);
        }

        return heatMapData;
    }

    private int calculateTravelTimeInMinutes(Coordinates destination, Coordinates source, int startTimeSeconds)
            throws Exception {
        List<Stop> destStops = findStop.CalculateAroundStops(destination.getLatitude(), destination.getLongitude(),
                5000);
        if (destStops.isEmpty()) {
            destStops = transitData.stoplist;
        }

        BaseStructures baseStructures = new BaseStructures();
        int maxRoundsUsedByAlgorithm = baseStructures.MAX_ROUNDS;
        RouteResult routeResult = coordinatePath.pathForCoordinateFinish(destStops, maxRoundsUsedByAlgorithm,
                source, startTimeSeconds, destination, findStop);
        if (!routeResult.getList().isEmpty() && routeResult != null) {
            int totalDuration = routeResult.getList().stream()
                    .mapToInt(step -> step.getDuration())
                    .sum();
            return totalDuration;
        }

        double walkTime = findStop.CalculateWalkToEnd(
                source.getLatitude(), source.getLongitude(),
                destination.getLatitude(), destination.getLongitude());
        return (int) walkTime;

    }

}
