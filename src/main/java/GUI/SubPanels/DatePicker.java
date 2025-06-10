package GUI.SubPanels;
import com.toedter.calendar.JDateChooser;
import javax.swing.*;
import java.awt.*;
import java.util.Date;
import java.util.Locale;

public class DatePicker extends JPanel {
    private final JDateChooser dateChooser;

    //Functionality for selecting the date
    public DatePicker() {
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        JLabel label = new JLabel("Departure date:");
        label.setAlignmentX(LEFT_ALIGNMENT);
        add(label);

        dateChooser = new JDateChooser();
        dateChooser.setDateFormatString("yyyyMMdd");
        dateChooser.setPreferredSize(new Dimension(200, 30));
        dateChooser.setMaximumSize(dateChooser.getPreferredSize());
        dateChooser.setAlignmentX(LEFT_ALIGNMENT);
        dateChooser.setLocale(Locale.ENGLISH);
        add(dateChooser);
    }

    public Date getSelectedDate() {
        return dateChooser.getDate();
    }

}
