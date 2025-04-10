package GUI;

import javax.swing.JLabel;
import javax.swing.JPanel;

public class StopsActionPanel extends ActionPanel {

    public StopsActionPanel() {
        initComponents();
    }

    @Override
    public String getName() {
        return "Activate/Deactivate Stops";
    }

    @Override
    public void initComponents() {
        // Initialize components here
        JLabel label = new JLabel("This is a stops panel");
        add(label);
    }

}
