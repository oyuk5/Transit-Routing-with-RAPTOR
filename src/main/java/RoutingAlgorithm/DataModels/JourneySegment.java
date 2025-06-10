package RoutingAlgorithm.DataModels;

import RoutingAlgorithm.Utils.Time.TimeUtils;
import Models.Route.RouteStep;
import Models.Route.RouteStepRide;
import Models.Route.RouteStepWalk;

public class JourneySegment {
    public final String previousStopId;
    public final String arrivalStopIdCurrentSegment;
    public final String tripId;
    public final boolean isTransfer;
    public final int arrivalTime;
    public final int timeAtPrevStopBeforeAction;

    // origin stop
    public JourneySegment(String originStopId, int departureTime) {
        this.previousStopId = null;
        this.arrivalStopIdCurrentSegment = originStopId;
        this.tripId = null;
        this.isTransfer = true;
        this.arrivalTime = departureTime;
        this.timeAtPrevStopBeforeAction = departureTime;
    }

    // for other stops
    public JourneySegment(String previousStopId, String arrivalStopIdCurrentSegment, String tripId, boolean isTransfer,
            int arrivalTime, int timeAtPrevStopBeforeAction) {
        this.previousStopId = previousStopId;
        this.arrivalStopIdCurrentSegment = arrivalStopIdCurrentSegment;
        this.tripId = tripId;
        this.isTransfer = isTransfer;
        this.arrivalTime = arrivalTime;
        this.timeAtPrevStopBeforeAction = timeAtPrevStopBeforeAction;
    }

    // display path
    @Override
    public String toString() {
        TimeUtils timeUtils = new TimeUtils();
        if (previousStopId == null) {
            return "Start journey at stop [" + arrivalStopIdCurrentSegment + "] at "
                    + timeUtils.formatTime(timeAtPrevStopBeforeAction);
        } else if (isTransfer) {
            return "Walk from stop [" + previousStopId + "] (depart after "
                    + timeUtils.formatTime(timeAtPrevStopBeforeAction) + ") -> arrive at stop ["
                    + arrivalStopIdCurrentSegment + "] at " + timeUtils.formatTime(arrivalTime);
        } else {
            return "Trip " + tripId + ": board at [" + previousStopId + "] (after "
                    + timeUtils.formatTime(timeAtPrevStopBeforeAction) + ") -> arrive at ["
                    + arrivalStopIdCurrentSegment + "] at " + timeUtils.formatTime(arrivalTime);
        }
    }

    public String toGUIString() {
        TimeUtils timeUtils = new TimeUtils();
        if (previousStopId == null) {
            return "Start journey at stop [" + arrivalStopIdCurrentSegment + "] at "
                    + timeUtils.formatTime(timeAtPrevStopBeforeAction);
        } else if (isTransfer) {
            return "Walk from stop [" + previousStopId + "] (depart after "
                    + timeUtils.formatTime(timeAtPrevStopBeforeAction) + ") -> arrive at stop ["
                    + arrivalStopIdCurrentSegment + "] at " + timeUtils.formatTime(arrivalTime);
        } else {
            return "Board bus  [" + previousStopId + "] (after "
                    + timeUtils.formatTime(timeAtPrevStopBeforeAction) + ") -> arrive at ["
                    + arrivalStopIdCurrentSegment + "] at " + timeUtils.formatTime(arrivalTime);
        }
    }

    public RouteStep toRouteStep(){
        TimeUtils timeUtils = new TimeUtils();
        if(isTransfer){
            int duration = (arrivalTime-timeAtPrevStopBeforeAction) / 60;
            return new RouteStepWalk(arrivalStopIdCurrentSegment, duration, timeUtils.toHourMin(timeAtPrevStopBeforeAction));
        } else {
            int duration = (arrivalTime-timeAtPrevStopBeforeAction) / 60;
            return new RouteStepRide(arrivalStopIdCurrentSegment, duration, timeUtils.toHourMin(timeAtPrevStopBeforeAction), tripId);
        }
    }
}