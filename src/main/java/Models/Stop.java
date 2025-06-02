package Models;

public class Stop {

    private String stopId;
    private String name;
    private Coordinates coordinates;

    public Stop(String stopId, String name, Coordinates coordinates) {
        this.stopId = stopId;
        this.name = name;
        this.coordinates = coordinates;
    }

    public String getStopId() {
        return stopId;
    }

    public String getName() {
        return name;
    }

    public Coordinates getCoordinates() {
        return coordinates;
    }

    public void setStopId(String stopId) {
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
