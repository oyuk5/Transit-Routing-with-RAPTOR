package Trips.Utils;

public class WalkingMeters extends Walk{
    private double distance;
    private double time;

    public WalkingMeters(double distance) {
        this.distance = distance;
        walk();
    }

    void walk() {
        time = distance / AVG_WALKING_SPEED;
    }

    public double getTime() {
        return time;
    }
}