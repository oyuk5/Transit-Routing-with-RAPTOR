package RoutingAlgorithm.Utils;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Map;

import RoutingAlgorithm.DataModels.Records.Calendar;
import RoutingAlgorithm.DataModels.TransitData;

public class CalendarUtil {

    private static final DateTimeFormatter DATEFORMATTER = DateTimeFormatter.ofPattern("yyyyMMdd");

    public boolean isTripValidForDate(String serviceId, LocalDate date) {
        Map<String, Calendar> calendars = TransitData.getInstance().calendars;
        Calendar calendar = calendars.get(serviceId);
        if (date == null)
            return true;
        if (calendar == null) {
            return false;
        }

        DayOfWeek dayOfWeek = date.getDayOfWeek();
        return switch (dayOfWeek) {
            case MONDAY -> calendar.monday();
            case TUESDAY -> calendar.tuesday();
            case WEDNESDAY -> calendar.wednesday();
            case THURSDAY -> calendar.thursday();
            case FRIDAY -> calendar.friday();
            case SATURDAY -> calendar.saturday();
            case SUNDAY -> calendar.sunday();
        };
    }

    public LocalDate parseDate(String dateTime) {
        String[] parts = dateTime.split(" ");
        if (parts.length > 0) {
            try {
                return LocalDate.parse(parts[0], DATEFORMATTER);
            } catch (DateTimeParseException e) {

            }
        }
        return null;
    }

    public String parseTime(String dateTime) {
        if (dateTime == null)
            return "12:00:00";
        String[] parts = dateTime.split(" ");
        String timePart = parts.length > 1 ? parts[1] : parts[0];
        if (!timePart.matches("\\d{1,2}:\\d{2}(:\\d{2})?"))
            return "12:00:00";
        if (timePart.length() == 5)
            return timePart + ":00";
        return timePart;
    }

}