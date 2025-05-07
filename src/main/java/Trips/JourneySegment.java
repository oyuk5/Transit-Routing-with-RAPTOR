package Trips;

import Trips.Utils.TimeUtils;

class JourneySegment {
    TimeUtils timeUtils = new TimeUtils();
    String previousStopId;
    String tripId;
    boolean isTransfer;
    int arrivalTime;
    int boardingTimeAtPreviousStop;

    JourneySegment(String previousStopId, String tripId, boolean isTransfer, int arrivalTime,
            int boardingTimeAtPreviousStop) {
        this.previousStopId = previousStopId;
        this.tripId = tripId;
        this.isTransfer = isTransfer;
        this.arrivalTime = arrivalTime;
        this.boardingTimeAtPreviousStop = boardingTimeAtPreviousStop;
    }

    JourneySegment(String previousStopId, String tripId, boolean isTransfer, int arrivalTime) {
        this(previousStopId, tripId, isTransfer, arrivalTime, -1);
    }

    @Override
    public String toString() {
        if (isTransfer) {
            return String.format("Walk from stop %s, arriving at %s at %s",
                    previousStopId, 
                                    
                    "current_stop", 
                    timeUtils.formatTime(arrivalTime));
        } else if (tripId != null) {
            return String.format("Take trip %s from stop %s (boarded after arriving at %s), arriving at %s at %s",
                    tripId,
                    previousStopId,
                    timeUtils.formatTime(boardingTimeAtPreviousStop), 
                    "current_stop", 
                    timeUtils.formatTime(arrivalTime));
        }
        return String.format("Start at origin %s at %s",
                "origin_stop", 
                timeUtils.formatTime(arrivalTime));

    }

    // Helper method to create a more informative toString when printing the path
    public String toStringWithPathContext(String currentStopId) {
        if (isTransfer) {
            return String.format("Walk from stop [%s] -> arrive at stop [%s] at %s",
                    previousStopId,
                    currentStopId,
                    timeUtils.formatTime(arrivalTime));
        } else if (tripId != null) {
            return String.format("Trip %s: board at [%s] (after %s) -> arrive at [%s] at %s",
                    tripId,
                    previousStopId,
                    timeUtils.formatTime(boardingTimeAtPreviousStop),
                    currentStopId,
                    timeUtils.formatTime(arrivalTime));
        } 
            return String.format("Start at origin [%s] at %s",
                    currentStopId,
                    timeUtils.formatTime(arrivalTime));

    }
}