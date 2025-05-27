package RoutingAlgorithm.Utils.Walk;

public abstract class Walk {
    final double AVG_WALKING_SPEED = 4.827 / 3.6;

    abstract void walk();

    public abstract double getTime();
}
