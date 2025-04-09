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

/**
 * This example demonstrate the use of different {@link TileFactory} elements.
 * @author Martin Steiger
 */
public class MapWindow
{
    /**
     * @param args the program args (ignored)
     */
    public static void main(String[] args)
    {
        // Setup JXMapViewer
        final JXMapViewer mapViewer = new JXMapViewer();
        mapViewer.setLayout(new BorderLayout());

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

        JPanel panel = new JPanel();
        JLabel label = new JLabel("Choose an option");

        String[] tfLabels = new String[]{"Plan journey", "Heatmap", "Activate/deactivate stops"};

        final JComboBox combo = new JComboBox(tfLabels);
        combo.addItemListener(new ItemListener()
        {
            @Override
            public void itemStateChanged(ItemEvent e)
            {
                System.out.println(mapViewer.getViewportBounds());
                System.out.println(mapViewer.getZoom());
            }
        });

        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.add(label);
        panel.add(combo);

        // Display the viewer in a JFrame
        JFrame frame = new JFrame("RoutePlanner GUI");
        frame.setLayout(new BorderLayout());
        frame.add(panel, BorderLayout.WEST);
        frame.add(mapViewer);
        frame.setSize(800, 600);
        frame.setMinimumSize(frame.getSize());
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setVisible(true);
    }

}
