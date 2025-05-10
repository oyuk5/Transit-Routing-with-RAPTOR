package GUI.SubPanels.ActionPanels;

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

import GUI.Utilities.MediatorGUI;

import javax.smartcardio.Card;
import javax.swing.Box;
import javax.swing.BoxLayout;

public abstract class ActionPanel extends JPanel{

    private MediatorGUI mediator;

    public ActionPanel(MediatorGUI mediator) {
        setMediator(mediator);
        initComponents();
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBorder(javax.swing.BorderFactory.createEmptyBorder(5, 5, 5, 5)); // padding
    }

    public abstract String getName();
    public abstract void initComponents();

    public void setMediator(MediatorGUI mediator) {
        this.mediator = mediator;
    }
    public MediatorGUI getMediator() {
        return mediator;
    }
    public void clearComponents(){
        removeAll();
        revalidate();
        repaint();
    };
}
