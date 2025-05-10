package GUI.SubPanels;

import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.GridLayout;
import java.awt.Label;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.ItemEvent;
import java.awt.event.ItemListener;
import java.util.ArrayList;
import java.util.List;
import models.Coordinates;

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

import GUI.Utilities.MapClickListener;
import GUI.Utilities.MediatorGUI;


public class ChooseCoordinatePanel extends JPanel implements MapClickListener {

    private JTextField textFieldLon;
    private JTextField textFieldLat;
    private MediatorGUI mediator;

    public ChooseCoordinatePanel(MediatorGUI mediator) {
        this.mediator = mediator;
        initComponents();
    }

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
