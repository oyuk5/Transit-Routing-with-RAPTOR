package RoutingAlgorithm.Utils.Time;

public class TimeUtils {
    private final int INFINITY = Integer.MAX_VALUE; // Define INFINITY as a constant
    public int timeToSeconds(String timeStr) {
        if (timeStr == null || timeStr.isEmpty()) {
            return INFINITY;
        }
        try {
            String[] parts = timeStr.split(":");
            int hours = Integer.parseInt(parts[0]);
            int minutes = Integer.parseInt(parts[1]);
            int seconds = Integer.parseInt(parts[2]);
            return hours * 3600 + minutes * 60 + seconds;
        } catch (Exception e) {
            //System.err.println("Not possible to retrieve seconds from time" + timeStr + " - " + e.getMessage());
            return INFINITY;
        }
    }

    public String formatTime(int totalSeconds) {
         if (totalSeconds == INFINITY) return "INFINITY";
         int hours = (totalSeconds / 3600) % 24;
         int minutes = (totalSeconds % 3600) / 60;
         int seconds = totalSeconds % 60;
         return String.format("%02d:%02d:%02d", hours, minutes, seconds);
     }

     public String toHourMin(String stringtime) {
        try {
            String[] parts = stringtime.split(":");
            int hours = Integer.parseInt(parts[0]);
            int minutes = Integer.parseInt(parts[1]);
            return String.format("%02d:%02d", hours, minutes);
        } catch (Exception e) {
            System.err.println("Not possible to retrieve seconds from time" + stringtime + " - " + e.getMessage());
            return null;
        }
     }

     public String toHourMin(int seconds) {
        if (seconds == INFINITY) return "INFINITY";
        int hours = seconds / 3600;
        int minutes = (seconds % 3600) / 60;
        return String.format("%02d:%02d", hours, minutes);
     }

}
