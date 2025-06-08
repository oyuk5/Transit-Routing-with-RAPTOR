package GUI.Utilities.Waypoint;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.event.MouseListener;

import javax.swing.JButton;

import org.jxmapviewer.viewer.DefaultWaypoint;

import Models.Coordinates;

public class MyWaypoint extends DefaultWaypoint {

    private JButton button;
    private Color color;
    private Coordinates coord;
    
    public MyWaypoint(Coordinates coordinates){
        super(coordinates.getLatitude(), coordinates.getLongitude());
        this.coord = coordinates;
        button = new JButton();
        button.setSize(24, 24);
        button.setPreferredSize(new Dimension(24, 24));
        button.setVisible(true);
        color = Color.BLUE;
    }

    public MyWaypoint(Coordinates coordinates, Color newColor){
        super(coordinates.getLatitude(), coordinates.getLongitude());
        color = newColor;
    }

    public Coordinates getCoordinates()
    {
        return coord;
    }

    public Color getColor()
    {
        return color;
    }

    public JButton getButton()
    {
        return button;
    }

    public void addActionListener(MouseListener listener){
        button.addMouseListener(listener);
    }


}
