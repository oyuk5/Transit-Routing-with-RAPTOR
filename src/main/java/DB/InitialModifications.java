package DB;

import java.sql.Connection;

public class InitialModifications extends SQL {

    Connection conn;

    public InitialModifications(Connection conn){
        this.conn = conn;
    }

    public void modifyGTFS() throws Exception{
        setArrivalTimeToDepartureForFirstStops();
    } 

    private void setArrivalTimeToDepartureForFirstStops() throws Exception{
        //make it impossible to go in loop
        String sql = """
                UPDATE stop_times 
                SET arrival_time = departure_time 
                WHERE stop_sequence = 1 AND arrival_time != departure_time;
                """;;

        executeSQL(conn, sql);
    }
}
