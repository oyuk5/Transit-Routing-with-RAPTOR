package GUI.SubPanels.ActionPanels;

import javax.swing.BoxLayout;
import javax.swing.JOptionPane;
import javax.swing.JPanel;

import GUI.Utilities.MediatorGUI;

public abstract class ActionPanel extends JPanel {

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

    public void clearComponents() {
        mediator.getController().clearOverlayPainter();
    };

    public void onOpen() {

    };

    protected void showError(String message) {
        JOptionPane.showMessageDialog(this,
                message,
                "Error",
                JOptionPane.ERROR_MESSAGE);
    }

}
