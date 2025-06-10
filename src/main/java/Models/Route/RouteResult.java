package Models.Route;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class RouteResult {
    private List<RouteStep> steps;
    
    public RouteResult() {
        this.steps = new ArrayList<>();
    }

    public RouteResult(List<RouteStep> steps) {
        this.steps = steps;
    }
    public void addRouteStep(RouteStep step) {
        this.steps.add(step);
    }

    public Map[] toJSON(){
        Map[] json = new Map[steps.size()];
        for (int i = 0; i < steps.size(); i++) {
            json[i] = steps.get(i).toJSON();
        }
        return json;
    }


    public List<RouteStep> getList(){
        return steps;
    }


    public String toString(){
        String result = "";
        for (int i = 0; i < steps.size(); i++) {
            result += steps.get(i).toString() + "\n";
        }
        RouteStep last = steps.get(steps.size()-1);
        result += "Arrive at "+ last.getTo().toString() +" at "+ finalPoint(last.getStartTime(), last.getDuration());
        return result;
    }

    private String finalPoint(String start, int duration){
        String[] parts = start.split(":");
        int hours = Integer.parseInt(parts[0]);
        int minutes = Integer.parseInt(parts[1]);

        if (minutes < 0) minutes = 0;
        if (minutes > 59) minutes = 59;

        int totalMinutes = hours * 60 + minutes + duration;

        
        int finalHours = (totalMinutes / 60) % 24;
        int finalMinutes = totalMinutes % 60;

        return String.format("%02d:%02d", finalHours, finalMinutes);
    }
}
