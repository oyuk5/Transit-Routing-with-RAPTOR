package Trips;

public class StopTrip {
    private String trip_id;
    private String arrival_time;
    private String departure_time;

    StopTrip(String trip_id, String arrival_time, String departure_time) {
        this.trip_id = trip_id;
        this.arrival_time = arrival_time;
        this.departure_time = departure_time;
    }

    public String getTrip_id() {
        return trip_id;
    }

    public String getArrival_time() {
        return arrival_time;
    }

    public String getDeparture_time() {
        return departure_time;
    }

    @Override
    public String toString() {
        return trip_id + " " + arrival_time + " " + departure_time;
    }
}
