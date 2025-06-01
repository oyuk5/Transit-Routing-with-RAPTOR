package RoutingAlgorithm.DisplayPath;


import Models.Coordinates;
import Models.Route.RouteResult;
import Models.Route.RouteStepWalk;
import RoutingAlgorithm.Raptor.BaseStructures;
import RoutingAlgorithm.Utils.Time.TimeUtils;

public class Display extends BaseStructures {
    private TimeUtils timeUtils = new TimeUtils();
    CoordinatePath coordinatePath = new CoordinatePath();

    public RouteResult pathForWalking(
        Coordinates startCoordinates,
        int startTimeSeconds,
        Coordinates endCoordinates,
        int finalWalkTimeSeconds) {
            ///*
            System.out.println("Walk from Coordinates (" + String.format("%.5f", startCoordinates.getLatitude())
                + ", " + String.format("%.5f", startCoordinates.getLongitude()) + ")"
                + " (start at " + timeUtils.formatTime(startTimeSeconds) + ")"
                + " -> arrive at Coordinates (" + String.format("%.5f", endCoordinates.getLatitude()) + ", "
                + String.format("%.5f", endCoordinates.getLongitude()) + ") at "
                + timeUtils.formatTime(finalWalkTimeSeconds));;
            ///*
            RouteResult route = new RouteResult();
            route.addRouteStep(new RouteStepWalk(endCoordinates, finalWalkTimeSeconds, timeUtils.toHourMin(startTimeSeconds)));
        return route;
    }

    public CoordinatePath getCoordinatePath() {
        return coordinatePath;
    }

}