package GUI;

import javax.swing.BoxLayout;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.CardLayout;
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

public class StopsActionPanel extends ActionPanel {

    public StopsActionPanel(MediatorGUI mediator) {
        super(mediator);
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
