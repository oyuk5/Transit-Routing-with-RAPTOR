package GUI;



import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.awt.event.ItemEvent;
import java.awt.event.ItemListener;
import java.util.Map;

import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.event.MouseInputListener;
import javax.swing.Box;
import javax.swing.BoxLayout;

import org.jxmapviewer.JXMapViewer;
import org.jxmapviewer.OSMTileFactoryInfo;
import org.jxmapviewer.input.PanMouseInputListener;
import org.jxmapviewer.input.ZoomMouseWheelListenerCursor;
import org.jxmapviewer.viewer.DefaultTileFactory;
import org.jxmapviewer.viewer.GeoPosition;
import org.jxmapviewer.viewer.TileFactory;
import org.jxmapviewer.viewer.TileFactoryInfo;
public class MediatorGUI {

    private JXMapViewer mapViewer = null;
    private ClickMapAdapter clickMapAdapter = null;
    private DatabaseAdapterGUI databaseAdapter = null;
    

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

    
}
