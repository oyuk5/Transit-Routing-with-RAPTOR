package RoutingAlgorithm;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import Models.Coordinates;
import Models.Route.RouteResult;
import Models.Stop;
import RoutingAlgorithm.DataModels.FootpathTransfersGenerator;
import RoutingAlgorithm.DataModels.TransitData;
import RoutingAlgorithm.DataModels.Records.StopData;
import RoutingAlgorithm.DataModels.Records.StopTime;
import RoutingAlgorithm.DisplayPath.Display;
import RoutingAlgorithm.Raptor.BaseStructures;
import RoutingAlgorithm.Raptor.RaptorAlgorithm;
import RoutingAlgorithm.Utils.FindStop;
import RoutingAlgorithm.Utils.Time.TimeUtils;

public class RaptorBuild {
    private final TimeUtils timeUtils = new TimeUtils();
    public RaptorBuild() throws Exception {
        TransitData transitData = new TransitData();
        transitData.initialize();
    }


    public RouteResult run(Coordinates source, Coordinates target, String departureTime) throws Exception{

        departureTime += ":00";
        FindStop findStop = new FindStop();

        List<Stop> startStops = TransitData.stoplist;
        List<Stop> destinationStops = TransitData.stoplist;
        
        /* 
        startStops = findStop.CalculateAroundStops(source.getLatitude(), source.getLongitude(), 5000);
        destinationStops = findStop.CalculateAroundStops(target.getLatitude(), target.getLongitude(), 5000);
        */

        HashMap<Stop, Integer> startStopTimes = new HashMap<>();
        for (Stop stop : startStops) {
            int departureTimeSec =(int)(timeUtils.timeToSeconds(departureTime) + findStop.CalculateWalkToStop(stop, source.getLatitude(), source.getLongitude()));
            startStopTimes.put(stop, departureTimeSec);
        }
        Display displayPath = new Display();
        
        RaptorAlgorithm raptor = new RaptorAlgorithm();
        raptor.run(startStopTimes, departureTime);
        BaseStructures baseStructures = new BaseStructures();
        int maxRoundsUsedByAlgorithm = baseStructures.MAX_ROUNDS;
        return displayPath.getCoordinatePath().pathForCoordinateFinish(destinationStops,maxRoundsUsedByAlgorithm, source, timeUtils.timeToSeconds(departureTime), target, findStop);
    }


    public void closeStops(Set<Stop> chosenStops, boolean withRoutes){
        for (Stop stop : chosenStops) {
                TransitData.stoplist.remove(stop);
                StopData stopData = new StopData(stop.getStopId(), stop.getCoordinates().getLatitude(), stop.getCoordinates().getLongitude());
                TransitData.stopsData.remove(stopData);
                TransitData.allStopIds.remove(stop.getStopId());
                
        }
        TransitData.loadRoutesServingStops();
        FootpathTransfersGenerator footpathTransfersGenerator = new FootpathTransfersGenerator();
        TransitData.footpathGraph = footpathTransfersGenerator.generateFootpathTransfers(TransitData.stopsData);
        Map<String, List<StopTime>> stopTimesByTripIdMap = TransitData.loadStopTimesGroupedByTrip();
        
        Map<String, String> tripIdToRouteIdMap = TransitData.loadTripToRouteMapping();
        TransitData.loadTripsByIdsAndRouteToTrips(stopTimesByTripIdMap, tripIdToRouteIdMap);
    }

     public void openStops(Set<Stop> stops, String closedStopName, boolean withRoutes){
        for (Stop stop : stops) {
            if (stop.getName().equalsIgnoreCase(closedStopName)) {
                TransitData.stoplist.add(stop);
                StopData stopData = new StopData(stop.getStopId(), stop.getCoordinates().getLatitude(), stop.getCoordinates().getLongitude());
                TransitData.stopsData.add(stopData);
                TransitData.allStopIds.add(stop.getStopId());  
            }
        }
        TransitData.loadRoutesServingStops();
        FootpathTransfersGenerator footpathTransfersGenerator = new FootpathTransfersGenerator();
        TransitData.footpathGraph = footpathTransfersGenerator.generateFootpathTransfers(TransitData.stopsData);
        Map<String, List<StopTime>> stopTimesByTripIdMap = TransitData.loadStopTimesGroupedByTrip();
        Map<String, String> tripIdToRouteIdMap = TransitData.loadTripToRouteMapping();
        TransitData.loadTripsByIdsAndRouteToTrips(stopTimesByTripIdMap, tripIdToRouteIdMap);

    }
    
}
