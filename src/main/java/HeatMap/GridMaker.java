package HeatMap;

import java.util.ArrayList;
import java.util.List;

import GUI.Utilities.DatabaseAdapterGUI;
import Models.Coordinates;

public class GridMaker {
    private Coordinates leftAngleCoordinates, rightAngleCoordinates;
    private DatabaseAdapterGUI databaseAdapter;
    public GridMaker() throws Exception {
        this.databaseAdapter = new DatabaseAdapterGUI();
        this.leftAngleCoordinates = databaseAdapter.getMinimumCoordinates();
        this.rightAngleCoordinates = databaseAdapter.getMaximumCoordinates();
    }
    protected List<Coordinates> generateGridPoints(int gridSize) {
        List<Coordinates> points = new ArrayList<>();
        
        double latStep = (rightAngleCoordinates.getLatitude() - leftAngleCoordinates.getLatitude()) / (gridSize - 1);
        double lonStep = (rightAngleCoordinates.getLongitude() - leftAngleCoordinates.getLongitude()) / (gridSize - 1);
        
        for (int i = 0; i < gridSize; i++) {
            for (int j = 0; j < gridSize; j++) {
                double lat = leftAngleCoordinates.getLatitude() + i * latStep;
                double lon = leftAngleCoordinates.getLongitude() + j * lonStep;
                points.add(new Coordinates(lat, lon));
            }
        }
        
        return points;
    }
    
}
