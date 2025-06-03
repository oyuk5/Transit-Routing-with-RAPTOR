package GUI.SubPanels;

import javax.swing.BoxLayout;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.GridLayout;
import java.awt.event.ItemEvent;
import java.awt.event.ItemListener;
import java.util.ArrayList;
import java.util.List;

import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.event.MouseInputListener;
import javax.smartcardio.Card;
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

import GUI.SubPanels.ActionPanels.ActionPanel;
import GUI.SubPanels.ActionPanels.HeatmapActionPanel;
import GUI.SubPanels.ActionPanels.RouteActionPanel;
import GUI.SubPanels.ActionPanels.StopsActionPanel;
import GUI.Utilities.MediatorGUI;
import RoutingAlgorithm.Raptor.RaptorAlgorithm;

public class ControlPanel extends JPanel {

    private MediatorGUI mediator;

    public ControlPanel(MediatorGUI mediator) {
        this.mediator = mediator;
        initComponents();
    }

    public void initComponents() {
        // Initialize components here

        List<ActionPanel> actionPanelList = new ArrayList<>();
        actionPanelList.add(new RouteActionPanel(mediator));
        actionPanelList.add(new HeatmapActionPanel(mediator));
        actionPanelList.add(new StopsActionPanel(mediator)); 

        
        CardLayout cardLayout = new CardLayout();
        JPanel actionPanelBox = new JPanel(cardLayout);
        List<String> actionPanelNames = new ArrayList<>();

        for(ActionPanel actionPanel : actionPanelList) {
            actionPanelBox.add(actionPanel, actionPanel.getName());
            actionPanelNames.add(actionPanel.getName());
        }

        // Simple multithreading toggle - student-level implementation
        JCheckBox multithreadingCheckbox = new JCheckBox("Enable Multithreading", RaptorAlgorithm.isMultithreadingEnabled());
        multithreadingCheckbox.setToolTipText("Toggle parallel processing of routes for faster computation");
        multithreadingCheckbox.addItemListener(e -> {
            boolean isSelected = (e.getStateChange() == ItemEvent.SELECTED);
            RaptorAlgorithm.setMultithreadingEnabled(isSelected);
            // Update tooltip to show current status
            multithreadingCheckbox.setToolTipText(isSelected ? 
                "Multithreading ON - Routes processed in parallel" : 
                "Multithreading OFF - Routes processed sequentially");
        });

        JLabel label = new JLabel("Choose an option");

        String[] actionLabels = actionPanelNames.toArray(new String[0]);
        
        JComboBox combo = new JComboBox<String>(actionLabels);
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
                    cardLayout.show(actionPanelBox, selected);
                }
            }
        });

        JPanel dialogPanel = new JPanel();
        dialogPanel.setLayout(new BoxLayout(dialogPanel, BoxLayout.Y_AXIS));
        
        // Add multithreading toggle at the top
        dialogPanel.add(multithreadingCheckbox);
        dialogPanel.add(Box.createVerticalStrut(10)); // Add some spacing
        
        dialogPanel.add(label);
        dialogPanel.add(combo);

        setLayout(new BorderLayout());
        add(dialogPanel, BorderLayout.NORTH);
        add(actionPanelBox, BorderLayout.CENTER);

    }
}
