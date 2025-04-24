package Trips;

class JourneySegment {
    TimeUtils timeUtils = new TimeUtils();
    String previousStopId;
    String tripId;
    boolean isTransfer;
    int arrivalTime;

    JourneySegment(String previousStopId, String tripId, boolean isTransfer, int arrivalTime) {
        this.previousStopId = previousStopId;
        this.tripId = tripId;
        this.isTransfer = isTransfer;
        this.arrivalTime = arrivalTime;
    }
     @Override
     public String toString() {
         // Output localization (can be configured)
         if (isTransfer) return "Walk from " + previousStopId + " arrival at " + timeUtils.formatTime(arrivalTime);
         if (tripId != null) return "Trip " + tripId + " from " + previousStopId + " arrival at " + timeUtils.formatTime(arrivalTime);
         // Assuming previousStopId is null for the starting segment
         return "Start from " + (previousStopId != null ? previousStopId : "origin") + " at " + timeUtils.formatTime(arrivalTime);
     }
}