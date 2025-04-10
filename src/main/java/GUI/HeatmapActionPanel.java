package GUI;

import javax.swing.JLabel;
import javax.swing.JPanel;

public class HeatmapActionPanel extends ActionPanel {

    public HeatmapActionPanel() {
        initComponents();
    }

    @Override
    public String getName() {
        return "Heatmap";
    }

    @Override
    public void initComponents() {
        // Initialize components here
        JLabel label = new JLabel("This is a heatmap panel");
        add(label);
    }

}
