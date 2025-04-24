package models;

public class Stop {

    private int stopId;
    private String name;
    private Coordinates coordinates;

    public Stop(int stopId, String name, Coordinates coordinates) {
        this.stopId = stopId;
        this.name = name;
        this.coordinates = coordinates;
    }

    public int getStopId() {
        return stopId;
    }

    public String getName() {
        return name;
    }

    public Coordinates getCoordinates() {
        return coordinates;
    }

    public void setStopId(int stopId) {
        this.stopId = stopId;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setCoordinates(Coordinates coordinates) {
        this.coordinates = coordinates;
    }

    @Override
    public String toString() {
        return "Stop{name='" + name + "' coordinates=" + coordinates + "}";
    }
}
