package GUI.SubPanels;

import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;

import java.awt.Color;

import Models.Coordinates;

import javax.swing.Box;

import GUI.Utilities.MediatorGUI;
import GUI.Utilities.Map.MapClickListener;


public class ChooseCoordinatePanel extends JPanel implements MapClickListener {

    private JTextField textFieldLon;
    private JTextField textFieldLat;
    private MediatorGUI mediator;
    private String name;

    public ChooseCoordinatePanel(MediatorGUI mediator, String name) {
        this.mediator = mediator;
        this.name = name;
        initComponents();
    }

    //Functionality for entering coordinates by clicking on map
    public void initComponents(){

        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBorder(javax.swing.BorderFactory.createEmptyBorder(5, 5, 5, 5)); // padding
        setBackground(Color.LIGHT_GRAY);

        

        JLabel labelLat = new JLabel("Latitude:");
        labelLat.setAlignmentX(LEFT_ALIGNMENT);
        add(labelLat);

        
        textFieldLat = new JTextField(15);
        textFieldLat.setMaximumSize(textFieldLat.getPreferredSize());
        textFieldLat.setAlignmentX(LEFT_ALIGNMENT);
        add(textFieldLat);

        add(Box.createVerticalStrut(10)); // spacing

        
        JLabel labelLon = new JLabel("Longitude:");
        labelLon.setAlignmentX(LEFT_ALIGNMENT);
        add(labelLon);

        
        textFieldLon = new JTextField(15);
        textFieldLon.setMaximumSize(textFieldLon.getPreferredSize());
        textFieldLon.setAlignmentX(LEFT_ALIGNMENT);
        add(textFieldLon);

        add(Box.createVerticalStrut(15)); // spacing

        JButton button = new JButton("Choose on map");
        button.setAlignmentX(LEFT_ALIGNMENT);
        button.addActionListener(e-> {
                if(mediator.getClickMapAdapter() != null) {
                    mediator.getClickMapAdapter().setMapClickListener((MapClickListener)this);
                } else {
                    System.out.println("Error: ClickMapAdapter is null");
                }     
        });
        add(button);
    }

    public String getNameListener(){
        return name;
    }

    public Coordinates getCoordinates() {
        // TODO: insert check for existance and for being float
        String latText = textFieldLat.getText();
        String lonText = textFieldLon.getText();
        float latitude = 0, longitude = 0;
        try {
            latitude = Float.parseFloat(latText);
            longitude = Float.parseFloat(lonText);
        } catch (Exception e) {
            // handles not double expressions
            System.out.println("Error: enter a number in the text field");
            return null;
        }
        
        return new Coordinates(latitude, longitude);
    }


    public void recieveCoordinates(Coordinates coordinates) {
        textFieldLon.setText(String.valueOf(coordinates.getLongitude()));
        textFieldLat.setText(String.valueOf(coordinates.getLatitude()));
    }

    public void clearComponents() {
        textFieldLon.setText("");
        textFieldLat.setText("");
    }

}
