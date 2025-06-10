package RoutingAlgorithm;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import GUI.Utilities.GUIRouteDisplayer;
import Models.Coordinates;
import Models.Route.RouteResult;
import Models.Stop;
import RoutingAlgorithm.DataModels.FootpathTransfersGenerator;
import RoutingAlgorithm.DataModels.Records.StopData;
import RoutingAlgorithm.DataModels.Records.StopTime;
import RoutingAlgorithm.DataModels.TransitData;
import RoutingAlgorithm.DisplayPath.Display;
import RoutingAlgorithm.Raptor.BaseStructures;
import RoutingAlgorithm.Raptor.RaptorAlgorithm;
import RoutingAlgorithm.Utils.CalendarUtil;
import RoutingAlgorithm.Utils.FindStop;
import RoutingAlgorithm.Utils.Time.TimeUtils;

public class RaptorBuild {
    private CalendarUtil calendarUtil;
    private final TimeUtils timeUtils = new TimeUtils();

    public RaptorBuild() throws Exception {
        TransitData.initializeInstance();
        this.calendarUtil = new CalendarUtil();
    }

    public RouteResult run(Coordinates source, Coordinates target, String departureDateTime) throws Exception {

        
        FindStop findStop = new FindStop();

        List<Stop> startStops = TransitData.getInstance().stoplist;
        List<Stop> destinationStops = TransitData.getInstance().stoplist;

        String departureTime = calendarUtil.parseTime(departureDateTime);
        LocalDate departureDate = calendarUtil.parseDate(departureDateTime);

        System.out.println("Departure date: " + departureDate);
        System.out.println("Departure time: " + departureTime);

        /*
         * startStops = findStop.CalculateAroundStops(source.getLatitude(),
         * source.getLongitude(), 5000);
         * destinationStops = findStop.CalculateAroundStops(target.getLatitude(),
         * target.getLongitude(), 5000);
         */

        HashMap<Stop, Integer> startStopTimes = new HashMap<>();
        for (Stop stop : startStops) {
            int departureTimeSec = (int) (timeUtils.timeToSeconds(departureTime)
                    + findStop.CalculateWalkToStop(stop, source.getLatitude(), source.getLongitude()));
            startStopTimes.put(stop, departureTimeSec);//takes into account both time to get to bus station and time until next bus arrives
        }
        Display displayPath = new Display();

        RaptorAlgorithm raptor = new RaptorAlgorithm();
        raptor.run(startStopTimes, departureDate);
        BaseStructures baseStructures = new BaseStructures();
        int maxRoundsUsedByAlgorithm = baseStructures.MAX_ROUNDS;
        return displayPath.getCoordinatePath().pathForCoordinateFinish(destinationStops, maxRoundsUsedByAlgorithm,
                source, timeUtils.timeToSeconds(departureTime), target, findStop);
    }

    public void closeStops(Set<Stop> chosenStops, boolean withRoutes) {
        for (Stop stop : chosenStops) {
            TransitData.getInstance().stoplist.remove(stop);
            StopData stopData = new StopData(stop.getStopId(), stop.getCoordinates().getLatitude(),
                    stop.getCoordinates().getLongitude());
            TransitData.getInstance().stopsData.remove(stopData);
            TransitData.getInstance().allStopIds.remove(stop.getStopId());

        }
        TransitData.getInstance().loadRoutesServingStops();
        FootpathTransfersGenerator footpathTransfersGenerator = new FootpathTransfersGenerator();
        TransitData.getInstance().footpathGraph = footpathTransfersGenerator
                .generateFootpathTransfers(TransitData.getInstance().stopsData);
        Map<String, List<StopTime>> stopTimesByTripIdMap = TransitData.getInstance().loadStopTimesGroupedByTrip();

        Map<String, String> tripIdToRouteIdMap = TransitData.getInstance().loadTripToRouteMapping();
        TransitData.getInstance().loadTripsByIdsAndRouteToTrips(stopTimesByTripIdMap, tripIdToRouteIdMap);
    }

    public void openStops(Set<Stop> stops, String closedStopName, boolean withRoutes) {
        for (Stop stop : stops) {
            if (stop.getName().equalsIgnoreCase(closedStopName)) {
                TransitData.getInstance().stoplist.add(stop);
                StopData stopData = new StopData(stop.getStopId(), stop.getCoordinates().getLatitude(),
                        stop.getCoordinates().getLongitude());
                TransitData.getInstance().stopsData.add(stopData);
                TransitData.getInstance().allStopIds.add(stop.getStopId());
            }
        }
        TransitData.getInstance().loadRoutesServingStops();
        FootpathTransfersGenerator footpathTransfersGenerator = new FootpathTransfersGenerator();
        TransitData.getInstance().footpathGraph = footpathTransfersGenerator
                .generateFootpathTransfers(TransitData.getInstance().stopsData);
        Map<String, List<StopTime>> stopTimesByTripIdMap = TransitData.getInstance().loadStopTimesGroupedByTrip();
        Map<String, String> tripIdToRouteIdMap = TransitData.getInstance().loadTripToRouteMapping();
        TransitData.getInstance().loadTripsByIdsAndRouteToTrips(stopTimesByTripIdMap, tripIdToRouteIdMap);

    }

}
