package GUI.SubPanels;

import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.SpinnerDateModel;
import java.util.Date;

//Functionality for picking the time
public class TimePicker extends JPanel {
 private final JSpinner timeSpinner;

    public TimePicker() {
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        JLabel label = new JLabel("Departure time (HH:MM):");
        label.setAlignmentX(LEFT_ALIGNMENT);
        add(label);

        timeSpinner = new JSpinner(new SpinnerDateModel());
        JSpinner.DateEditor timeEditor = new JSpinner.DateEditor(timeSpinner, "HH:mm");
        timeSpinner.setEditor(timeEditor);
        timeSpinner.setMaximumSize(timeSpinner.getPreferredSize());
        timeSpinner.setAlignmentX(LEFT_ALIGNMENT);
        add(timeSpinner);
    }

    public Date getSelectedTime() {
        return (Date) timeSpinner.getValue();
    }
}