package Trips.Utils;

abstract class Walk {
    final double AVG_WALKING_SPEED = 4.827 / 3.6;

    abstract void walk();
    abstract double getTime();
}

class WalkingMeters extends Walk{
    private double distance;
    private double time;

    public WalkingMeters(double distance) {
        this.distance = distance;
        walk();
    }

    void walk() {
        time = distance / AVG_WALKING_SPEED;
    }

    double getTime() {
        return time;
    }
}

class WalkingKiloMeters extends Walk{
    private double distance;
    private double time;

    public WalkingKiloMeters(double distance) {
        this.distance = distance;
        walk();
    }

    void walk() {
        time = distance * 1000 / AVG_WALKING_SPEED;
    }

    double getTime() {
        return time;
    }
}
