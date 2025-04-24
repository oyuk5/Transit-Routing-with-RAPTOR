package GUI;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.awt.event.ItemEvent;
import java.awt.event.ItemListener;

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


public class MapWindow
{

    private MediatorGUI mediator = new MediatorGUI();



    public void initGUI(){
        // Setup JXMapViewer
        JXMapViewer mapViewer = new JXMapViewer();
        mapViewer.setLayout(new BorderLayout());

        DatabaseAdapterGUI databaseAdapter = new DatabaseAdapterGUI();
        mediator.setDatabase(databaseAdapter);

        mediator.setMapViewer(mapViewer);

        TileFactoryInfo osmInfo = new OSMTileFactoryInfo();
        DefaultTileFactory osmFactory = new DefaultTileFactory(osmInfo);
        mapViewer.setTileFactory(osmFactory);

        GeoPosition vilnius = new GeoPosition(54.6872, 25.2797);

        // Set the focus
        mapViewer.setZoom(7);
        mapViewer.setAddressLocation(vilnius);

        // Add interactions
        MouseInputListener mia = new PanMouseInputListener(mapViewer);
        mapViewer.addMouseListener(mia);
        mapViewer.addMouseMotionListener(mia);
        mapViewer.addMouseWheelListener(new ZoomMouseWheelListenerCursor(mapViewer));

        ClickMapAdapter cma = new ClickMapAdapter(mapViewer);
        mapViewer.addMouseListener(cma);

        mediator.setClickMapAdapter(cma);

        JPanel controlPanel = new ControlPanel(mediator);
        

        // Display the viewer in a JFrame
        JFrame frame = new JFrame("RoutePlanner GUI");
        frame.setLayout(new BorderLayout());
        frame.add(controlPanel, BorderLayout.WEST);
        frame.add(mapViewer);
        frame.setSize(800, 600);
        frame.setMinimumSize(frame.getSize());
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setVisible(true);
    }

}
