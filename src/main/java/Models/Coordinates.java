package Models;

import java.util.HashMap;

public class Coordinates {
    double latitude;
    double longitude;
    public Coordinates(double latitude, double longitude) {
        this.latitude = latitude;
        this.longitude = longitude;
    }
    public double getLatitude() {
        return latitude;
    }
    public double getLongitude() {
        return longitude;
    }
    public void setLatitude(double latitude) {
        this.latitude = latitude;
    }
    public void setLongitude(double longitude) {
        this.longitude = longitude;
    }

    public String toString() {
        return "Coordinates{latitude='" + latitude + "' longitude=" + longitude + "}";
    }

    public HashMap<String, Double> toJSON() {
        HashMap<String, Double> coordinates = new HashMap<>();
        coordinates.put("lat", latitude);
        coordinates.put("lon", longitude);
        return coordinates;
    }
}
