package GUI;

import javax.swing.JLabel;
import javax.swing.JPanel;

public class RouteActionPanel extends ActionPanel {

    public RouteActionPanel() {
        initComponents();
    }

    @Override
    public String getName() {
        return "Plan Route";
    }

    @Override
    public void initComponents() {
        // Initialize components here
        JLabel label = new JLabel("This is a route planner");
        add(label);
    }

}
