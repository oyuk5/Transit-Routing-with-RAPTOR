package GUI;

import javax.swing.BoxLayout;
import javax.swing.ComboBoxModel;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.awt.event.ItemEvent;
import java.awt.event.ItemListener;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.util.ArrayList;
import java.util.List;

import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.MouseInputListener;
import javax.swing.text.JTextComponent;

import models.Stop;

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

        add(Box.createVerticalStrut(20));

        DatabaseAdapterGUI databaseAdapter = getMediator().getDatabase();
        List<Stop> stops;
        try {
            stops = databaseAdapter.getStops();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error connecting to the database: " + e.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        List<String> stopNames = new ArrayList<>();
        for (Stop stop : stops) {
            if (!stopNames.contains(stop.getName())) {
                stopNames.add(stop.getName());
            }
            
        }
        JComboBox<String> stopComboBox = new JComboBox<>(stopNames.toArray(new String[0]));
        stopComboBox.setEditable(true);

        JTextComponent editor = (JTextComponent) stopComboBox.getEditor().getEditorComponent();

        editor.addKeyListener(new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                String input = editor.getText();
                DefaultComboBoxModel<String> selectedModel = new DefaultComboBoxModel<>();
                for (String name : stopNames) {
                    if (name.toLowerCase().contains(input.toLowerCase())) {
                        selectedModel.addElement(name);
                    }
                }
                stopComboBox.setModel(selectedModel);
                editor.setText(input);
            }
        });
        stopComboBox.setSelectedItem(null); // Clear the selection
        stopComboBox.setMaximumRowCount(10); // Limit the number of visible items in the dropdown
        stopComboBox.setMinimumSize(new Dimension(200,30)); // Set the maximum size to the preferred size
        stopComboBox.setMaximumSize(new Dimension(200,30)); // Set the maximum size to the preferred size
        stopComboBox.setPrototypeDisplayValue("XXXXXXXXXXXXXXXXXXXXXX"); // Set the prototype display value to a string of the desired length
        stopComboBox.setAlignmentX(LEFT_ALIGNMENT);
        add(stopComboBox);
        add(Box.createVerticalStrut(20));

        // Button to simulate search
        JButton toggleButton = new JButton("Toggle");
        toggleButton.addActionListener(e -> {
            

            List<Stop> chosenStops = new ArrayList<>();
            String input = ((String) stopComboBox.getEditor().getItem()).trim();
            for (Stop stop : stops) {
                if (stop.getName().toLowerCase().equals(input.toLowerCase())) {
                    chosenStops.add(stop);
                }
            }

            if (!chosenStops.isEmpty()) {
                for (Stop stop : chosenStops) {
                    System.out.println("Toggle stop: " + stop);
                }
            } else {
                System.out.println("Not found: " + input);
            }
        });

        
        add(toggleButton);
        add(Box.createVerticalStrut(20));

        

    }


    @Override
    public void clearComponents() {
        
    }

}
