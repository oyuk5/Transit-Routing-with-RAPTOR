package RoutingAlgorithm.Utils.Walk;

public abstract class Walk {
    final double AVG_WALKING_SPEED = 5 / 3.6;

    abstract void walk();

    public abstract double getTime();
}
