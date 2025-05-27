package RoutingAlgorithm.DataModels;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Set;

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
    private TimeUtils timeUtils = new TimeUtils();
    private Connection conn;
    private FootpathTransfersGenerator footpathTransfersGenerator;

    public TransitData(Connection conn) {
        this.conn = conn;
        this.routesServingStops = new HashMap<>();
        this.allStopIds = new HashSet<>();
        this.tripsMapById = new HashMap<>();
        this.routeToTripsMap = new HashMap<>();
        this.footpathTransfersGenerator = new FootpathTransfersGenerator();

        List<StopData> stopsData = loadStopsData();
        for (StopData stop : stopsData) {
            allStopIds.add(stop.id());
        }
        System.out.println("All stop IDs loaded: " + allStopIds.size() + " stops found.");
        loadRoutesServingStops();
        footpathGraph = footpathTransfersGenerator.generateFootpathTransfers(stopsData);

        Map<String, List<StopTime>> stopTimesByTripIdMap = loadStopTimesGroupedByTrip();
        Map<String, String> tripIdToRouteIdMap = loadTripToRouteMapping();
        loadTripsByIdsAndRouteToTrips(stopTimesByTripIdMap, tripIdToRouteIdMap);

    }

    private List<StopData> loadStopsData() {
        List<StopData> stops = new ArrayList<>();
        String sql = "SELECT stop_id, stop_lat, stop_lon FROM stops";
        try (PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                stops.add(new StopData(
                    rs.getString("stop_id"),
                    rs.getDouble("stop_lat"),
                    rs.getDouble("stop_lon")
                ));
            }
        } catch (SQLException e) {
            System.err.println(e.getMessage());
        }
        return stops;
    }

    private void loadRoutesServingStops() {
        String sql = "SELECT DISTINCT t.route_id, st.stop_id " +
                "FROM stop_times st JOIN trips t ON st.trip_id = t.trip_id ";
        try (var stmt = conn.createStatement(); var rs = stmt.executeQuery(sql)) {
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
        String sql = "SELECT trip_id, arrival_time, departure_time, stop_id, stop_sequence " +
                "FROM stop_times ORDER BY trip_id, stop_sequence";
        try (PreparedStatement pstmt = conn.prepareStatement(sql);
                ResultSet rs = pstmt.executeQuery()) {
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
        catch (SQLException e) {
            System.err.println("Error loading stop times: " + e.getMessage());
        }
        return stopTimesByTrip;
    }

    private Map<String, String> loadTripToRouteMapping() {
        Map<String, String> tripRouteMap = new HashMap<>();
        String sql = "SELECT trip_id, route_id FROM trips";
        try (PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) {
                tripRouteMap.put(rs.getString("trip_id"), rs.getString("route_id"));
            }
        }
        catch (SQLException e) {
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
