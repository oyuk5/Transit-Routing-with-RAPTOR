package GUI;

import javax.swing.BoxLayout;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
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

public class ControlPanel extends JPanel {



    public ControlPanel(){
        initComponents();
    }

    public void initComponents() {
        // Initialize components here
        
        JLabel label = new JLabel("Choose an option");

        String[] tfLabels = new String[]{"Plan journey", "Heatmap", "Activate/deactivate stops"};

        JComboBox combo = new JComboBox(tfLabels);
        combo.addItemListener(new ItemListener()
        {
            @Override
            public void itemStateChanged(ItemEvent e)
            {
                if (e.getStateChange() == ItemEvent.SELECTED)
                {
                    String selected = (String) e.getItem();
                    // Handle the selected option here
                    System.out.println("Selected: " + selected);
                }
            }
        });

        JPanel dialogPanel = new JPanel();
        dialogPanel.setLayout(new BoxLayout(dialogPanel, BoxLayout.Y_AXIS));
        dialogPanel.add(label);
        dialogPanel.add(combo);

        setLayout(new BorderLayout());
        add(dialogPanel, BorderLayout.NORTH);
    }
}
