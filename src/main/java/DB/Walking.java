package DB;

abstract class Walk {
    final double AVG_WALKING_SPEED = 5 / 3.6;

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


