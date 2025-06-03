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
import Models.Stop;
import Models.Coordinates;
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
    private TimeUtils timeUtils = new TimeUtils();

    private FootpathTransfersGenerator footpathTransfersGenerator;

    private SQL sql;

    public TransitData() {
        this.sql = new SQL();
        this.routesServingStops = new HashMap<>();
        this.allStopIds = new HashSet<>();
        this.tripsMapById = new HashMap<>();
        this.routeToTripsMap = new HashMap<>();
        this.footpathTransfersGenerator = new FootpathTransfersGenerator();

        stoplist = loadStops();
        List<StopData> stopsData = loadStopsData();
        for (StopData stop : stopsData) {
            allStopIds.add(stop.id());
        }
        System.err.println("All stop IDs loaded: " + allStopIds.size() + " stops found.");
        loadRoutesServingStops();
        footpathGraph = footpathTransfersGenerator.generateFootpathTransfers(stopsData);

        Map<String, List<StopTime>> stopTimesByTripIdMap = loadStopTimesGroupedByTrip();
        Map<String, String> tripIdToRouteIdMap = loadTripToRouteMapping();
        loadTripsByIdsAndRouteToTrips(stopTimesByTripIdMap, tripIdToRouteIdMap);

    }

    private List<Stop> loadStops() {
        List<Stop> stops = new ArrayList<>();
        String querry = "SELECT stop_id, stop_name, stop_lat, stop_lon FROM stops";
        try (ResultSet rs = sql.getPreparedResultSet(querry)) {
            while (rs.next()) {
                stops.add(new Stop(
                    rs.getString("stop_id"),
                    rs.getString("stop_name"),
                    new Coordinates(
                    rs.getDouble("stop_lat"),
                    rs.getDouble("stop_lon"))
                ));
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
                    rs.getDouble("stop_lon")
                ));
            }
        } catch (Exception e) {
            System.err.println("Error loading stops data: " + e.getMessage());
        }
        return stops;
    }

    private void loadRoutesServingStops() {
        String querry = "SELECT DISTINCT t.route_id, st.stop_id " +
                "FROM stop_times st JOIN trips t ON st.trip_id = t.trip_id ";
        try (ResultSet rs = sql.getPreparedResultSet(querry)) {
            while (rs.next()) {
                String routeId = rs.getString("route_id");
                String stopId = rs.getString("stop_id");
                routesServingStops.computeIfAbsent(stopId, k -> new HashSet<>()).add(routeId);
            }
        } catch (Exception e) {
            System.err.println("Error fetching routes serving stops: " + e.getMessage());
        }
    }

    private Map<String, List<StopTime>> loadStopTimesGroupedByTrip()  {
        Map<String, List<StopTime>> stopTimesByTrip = new HashMap<>();
        String querry = "SELECT trip_id, arrival_time, departure_time, stop_id, stop_sequence " +
                "FROM stop_times ORDER BY trip_id, stop_sequence";
        try (ResultSet rs = sql.getPreparedResultSet(querry)) {
            while (rs.next()) {
                String tripId = rs.getString("trip_id");
                stopTimesByTrip.computeIfAbsent(tripId, k -> new LinkedList<>())
                        .add(new StopTime(
                                rs.getString("stop_id"),
                                timeUtils.timeToSeconds(rs.getString("arrival_time")),
                                timeUtils.timeToSeconds(rs.getString("departure_time")),
                                rs.getInt("stop_sequence")));
            }
        }
        catch (Exception e) {
            System.err.println("Error loading stop times: " + e.getMessage());
        }
        return stopTimesByTrip;
    }

    private Map<String, String> loadTripToRouteMapping() {
        Map<String, String> tripRouteMap = new HashMap<>();
        String querry = "SELECT trip_id, route_id FROM trips";
        try (ResultSet rs = sql.getPreparedResultSet(querry)) {
            while (rs.next()) {
                tripRouteMap.put(rs.getString("trip_id"), rs.getString("route_id"));
            }
        }
        catch (Exception e) {
            System.err.println("Error loading trip to route mapping: " + e.getMessage());
        }
        return tripRouteMap;
    }

    private void loadTripsByIdsAndRouteToTrips (Map<String, List<StopTime>> stopTimesByTripIdMap,
            Map<String, String> tripIdToRouteIdMap) {
        for (Map.Entry<String, List<StopTime>> entry : stopTimesByTripIdMap.entrySet()) {
            String tripId = entry.getKey();
            List<StopTime> stopTimes = entry.getValue();
            String routeId = tripIdToRouteIdMap.get(tripId);
            Trip trip = new Trip(tripId, routeId, stopTimes);
            tripsMapById.put(tripId, trip);
            routeToTripsMap.computeIfAbsent(routeId, k -> new ArrayList<>()).add(trip);
        }
    }

}
