package GUI.Utilities.Map;

import Models.Coordinates;

public interface MapClickListener {
    public void recieveCoordinates(Coordinates coordinates);
    public String getNameListener();
}
