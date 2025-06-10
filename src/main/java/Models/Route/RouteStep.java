package Models.Route;

import java.util.Map;

import Models.Coordinates;

public abstract class RouteStep {
    public abstract Map<String, Object> toJSON();
    public abstract String getMode();
    public abstract Coordinates getTo();
    public abstract int getDuration();
    public abstract String  getStartTime();

    protected String fixTime(String time){
        String[] parts = time.split(":");
        int hour = Integer.parseInt(parts[0]);
        int minute = Integer.parseInt(parts[1]);
        hour = hour % 24;
        String newTime = String.format("%02d:%02d", hour, minute);
        return newTime;
    }
}
