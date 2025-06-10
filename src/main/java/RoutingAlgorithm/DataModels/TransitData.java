package RoutingAlgorithm.DataModels;

import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Set;

import DB.SQL;
import GUI.SubPanels.ActionPanels.StopsActionPanel;
import Models.Coordinates;
import Models.Stop;
import RoutingAlgorithm.DataModels.Records.Calendar;
import RoutingAlgorithm.DataModels.Records.StopData;
import RoutingAlgorithm.DataModels.Records.StopTime;
import RoutingAlgorithm.DataModels.Records.Transfer;
import RoutingAlgorithm.DataModels.Records.Trip;
import RoutingAlgorithm.Utils.Time.TimeUtils;

public class TransitData {
    public Map<String, Set<String>> routesServingStops;
    public Set<String> allStopIds;
    public Map<String, Trip> tripsMapById;
    public Map<String, List<Trip>> routeToTripsMap;
    public Map<String, Set<Transfer>> footpathGraph;
    public List<Stop> stoplist;
    public List<StopData> stopsData;
    public Map<String, Calendar> calendars = new HashMap<>();
    
    public Map<String, String> tripToServiceMap = new HashMap<>();
    
    private TimeUtils timeUtils = new TimeUtils();
    private FootpathTransfersGenerator footpathTransfersGenerator;
    private static SQL sql;
    private static TransitData instance;

    public static void initializeInstance() {
        if (instance == null) {
            instance = new TransitData();
            instance.initialize();
        }
    }

    public static TransitData getInstance() {
        if (instance == null) {
            throw new IllegalStateException("TransitData not initialized. Call initializeInstance() first.");
        }
        return instance;
    }

    private TransitData() {
    }

    private void initialize() {
        this.sql = new SQL();
        this.routesServingStops = new HashMap<>();
        this.allStopIds = new HashSet<>();
        this.tripsMapById = new HashMap<>();
        this.routeToTripsMap = new HashMap<>();
        this.tripToServiceMap = new HashMap<>(); 
        this.footpathTransfersGenerator = new FootpathTransfersGenerator();
        StopsActionPanel.chosenStops = new ArrayList<>();

        stoplist = loadStops();
        stopsData = loadStopsData();
        for (StopData stop : stopsData) {
            allStopIds.add(stop.id());
        }
        System.err.println("All stop IDs loaded: " + allStopIds.size() + " stops found.");
        loadCalendar();
        loadRoutesServingStops();
        footpathGraph = footpathTransfersGenerator.generateFootpathTransfers(stopsData);

        loadAllTripToServiceMapping();
        
        Map<String, List<StopTime>> stopTimesByTripIdMap = loadStopTimesGroupedByTrip();
        Map<String, String> tripIdToRouteIdMap = loadTripToRouteMapping();
        loadTripsByIdsAndRouteToTrips(stopTimesByTripIdMap, tripIdToRouteIdMap);
    }

    private List<Stop> loadStops() {
        List<Stop> stops = new ArrayList<>();
        String querry = "SELECT stop_id, stop_name, stop_lat, stop_lon FROM stops";
        try (ResultSet rs = sql.getPreparedResultSet(querry)) {
            while (rs.next()) {
                Stop newStop = new Stop(
                        rs.getString("stop_id"),
                        rs.getString("stop_name"),
                        new Coordinates(
                                rs.getDouble("stop_lat"),
                                rs.getDouble("stop_lon")));
                stops.add(newStop);
            }
        } catch (Exception e) {
            System.err.println("Error loading stops: " + e.getMessage());
        }
        return stops;
    }

    private List<StopData> loadStopsData() {
        List<StopData> stops = new ArrayList<>();
        String querry = "SELECT stop_id, stop_lat, stop_lon FROM stops";
        try (ResultSet rs = sql.getPreparedResultSet(querry)) {
            while (rs.next()) {
                stops.add(new StopData(
                        rs.getString("stop_id"),
                        rs.getDouble("stop_lat"),
                        rs.getDouble("stop_lon")));
            }
        } catch (Exception e) {
            System.err.println("Error loading stops data: " + e.getMessage());
        }
        return stops;
    }

    private void loadCalendar() {
        LoadCalendar loadCalendar = new LoadCalendar();
        calendars = loadCalendar.load();
        System.err.println("Loaded " + calendars.size() + " calendar entries");
    }

    public void loadRoutesServingStops() {
        String querry = "SELECT DISTINCT t.route_id, st.stop_id " +
                "FROM stop_times st JOIN trips t ON st.trip_id = t.trip_id ";
        try (ResultSet rs = sql.getPreparedResultSet(querry)) {
            while (rs.next()) {
                String routeId = rs.getString("route_id");
                String stopId = rs.getString("stop_id");

                if (!checkIfChosenStopsContain(stopId)) {
                    routesServingStops.computeIfAbsent(stopId, k -> new HashSet<>()).add(routeId);
                }
            }
        } catch (Exception e) {
            System.err.println("Error fetching routes serving stops: " + e.getMessage());
        }
    }

    private void loadAllTripToServiceMapping() {
        System.err.println("Loading all trip to service mappings...");
        
        String query = "SELECT trip_id, service_id FROM trips";
        
        try (ResultSet rs = sql.getPreparedResultSet(query)) {
            while (rs.next()) {
                String tripId = rs.getString("trip_id");
                String serviceId = rs.getString("service_id");
                tripToServiceMap.put(tripId, serviceId);
            }
            System.err.println("Loaded " + tripToServiceMap.size() + " trip-service mappings total");
            
        } catch (Exception e) {
            System.err.println("Error loading all trip to service mappings: " + e.getMessage());
        }
    }

    public Map<String, List<StopTime>> loadStopTimesGroupedByTrip() {
        Map<String, List<StopTime>> stopTimesByTrip = new HashMap<>();
        String querry = "SELECT trip_id, arrival_time, departure_time, stop_id, stop_sequence " +
                "FROM stop_times ORDER BY trip_id, stop_sequence";
        try (ResultSet rs = sql.getPreparedResultSet(querry)) {
            while (rs.next()) {
                String tripId = rs.getString("trip_id");
                String stopId = rs.getString("stop_id");

                if (!checkIfChosenStopsContain(stopId)) {
                    stopTimesByTrip.computeIfAbsent(tripId, k -> new LinkedList<>())
                            .add(new StopTime(
                                    stopId,
                                    timeUtils.timeToSeconds(rs.getString("arrival_time")),
                                    timeUtils.timeToSeconds(rs.getString("departure_time")),
                                    rs.getInt("stop_sequence")));
                }
            }
        } catch (Exception e) {
            System.err.println("Error loading stop times: " + e.getMessage());
        }
        return stopTimesByTrip;
    }

    public Map<String, String> loadTripToRouteMapping() {
        Map<String, String> tripRouteMap = new HashMap<>();

        String query = "SELECT t.trip_id, t.route_id, st.stop_id FROM trips t " +
                "JOIN stop_times st ON t.trip_id = st.trip_id";

        try (ResultSet rs = sql.getPreparedResultSet(query)) {
            Map<String, String> tripToRoute = new HashMap<>();
            Map<String, Set<String>> tripToStops = new HashMap<>();

            while (rs.next()) {
                String tripId = rs.getString("trip_id");
                String routeId = rs.getString("route_id");
                String stopId = rs.getString("stop_id");

                tripToRoute.put(tripId, routeId);
                tripToStops.computeIfAbsent(tripId, k -> new HashSet<>()).add(stopId);
            }

            for (String tripId : tripToStops.keySet()) {
                Set<String> stopIds = tripToStops.get(tripId);

                boolean containsClosedStop = stopIds.stream()
                        .anyMatch(this::checkIfChosenStopsContain);

                if (!containsClosedStop) {
                    tripRouteMap.put(tripId, tripToRoute.get(tripId));
                } else {
                    System.out.println("Trip " + tripId + " ignored due to closed stop");
                }
            }

        } catch (Exception e) {
            System.err.println("Error loading trip to route mapping: " + e.getMessage());
        }

        return tripRouteMap;
    }

    public void loadTripsByIdsAndRouteToTrips(Map<String, List<StopTime>> stopTimesByTripIdMap,
            Map<String, String> tripIdToRouteIdMap) {
        tripsMapById.clear();
        routeToTripsMap.clear();
        
        System.err.println("Building trips from loaded data...");
        int processedTrips = 0;
        
        for (Map.Entry<String, List<StopTime>> entry : stopTimesByTripIdMap.entrySet()) {
            String tripId = entry.getKey();
            List<StopTime> stopTimes = entry.getValue();
            String routeId = tripIdToRouteIdMap.get(tripId);
            
            String serviceId = tripToServiceMap.get(tripId);
            
            if (serviceId == null) {
                System.err.println("Warning: No service ID found for trip " + tripId);
                serviceId = "unknown"; 
            }
            
            Trip trip = new Trip(tripId, routeId, serviceId, stopTimes);
            tripsMapById.put(tripId, trip);
            routeToTripsMap.computeIfAbsent(routeId, k -> new ArrayList<>()).add(trip);
            
            processedTrips++;
            if (processedTrips % 1000 == 0) {
                System.err.println("Processed " + processedTrips + " trips...");
            }
        }
        
        System.err.println("Built " + tripsMapById.size() + " trips and " + routeToTripsMap.size() + " routes");
    }

    private boolean checkIfChosenStopsContain(String stopId) {
        boolean contains = false;
        for (Stop stop : StopsActionPanel.chosenStops) {
            if (stop.getStopId().equals(stopId)) {
                contains = true;
                break;
            }
        }
        return contains;
    }
}