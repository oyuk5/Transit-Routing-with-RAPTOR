package RoutingAlgorithm.DataModels;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;

import DB.SQL;
import RoutingAlgorithm.DataModels.Records.Calendar;

public class LoadCalendar {
    private SQL sql;
    
    public LoadCalendar() {
        this.sql = new SQL();
    }
    
    protected Map<String, Calendar> load() {
        String sqlQuery = "SELECT service_id, monday, tuesday, wednesday, thursday, friday, saturday, sunday, start_date, end_date FROM calendar";
        try {
            ResultSet rs = sql.getResultSet(sqlQuery);
            Map<String, Calendar> calendarMap = new HashMap<>();
            
            while (rs.next()) {
                String serviceId = rs.getString("service_id");
                Calendar calendar = new Calendar(
                    serviceId,
                    rs.getInt("monday") == 1,
                    rs.getInt("tuesday") == 1,
                    rs.getInt("wednesday") == 1,
                    rs.getInt("thursday") == 1,
                    rs.getInt("friday") == 1,
                    rs.getInt("saturday") == 1,
                    rs.getInt("sunday") == 1
                );
                calendarMap.put(serviceId, calendar);
            }
            return calendarMap;
        } catch (SQLException e) {
            e.printStackTrace();
            return new HashMap<>(); 
        }
    }
}