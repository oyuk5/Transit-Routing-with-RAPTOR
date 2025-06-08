package GUI.Utilities;

import org.jxmapviewer.JXMapViewer;

import GUI.Utilities.Map.ClickMapAdapter;
import GUI.Utilities.Waypoint.OverlayController;
import RoutingAlgorithm.RaptorBuild;

public class MediatorGUI {

    private JXMapViewer mapViewer = null;
    private ClickMapAdapter clickMapAdapter = null;
    private DatabaseAdapterGUI databaseAdapter = null;
    private RaptorBuild raptorBuild;
    private OverlayController overlay;

    public MediatorGUI(){
        overlay = new OverlayController(this);
    }

    public OverlayController getController(){
        return overlay;
    }

    public void setMapViewer(JXMapViewer mapViewer) {
        this.mapViewer = mapViewer;
    }

    public JXMapViewer getMapViewer() {
        return mapViewer;
    }

    public void setClickMapAdapter(ClickMapAdapter clickMapMouseAdapter) {
        this.clickMapAdapter = clickMapMouseAdapter;
    }

    public ClickMapAdapter getClickMapAdapter() {
        return clickMapAdapter;
    }

    public void setDatabase(DatabaseAdapterGUI databaseAdapter) {
        this.databaseAdapter = databaseAdapter;
    }

    public DatabaseAdapterGUI getDatabase() {
        return databaseAdapter;
    }

    public void setRaptorBuild(RaptorBuild raptorBuild) {
        this.raptorBuild = raptorBuild;
    }

    public RaptorBuild getRaptorBuild() {
        return raptorBuild;
    }


}
