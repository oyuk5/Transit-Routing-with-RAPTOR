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
        return result;
    }
}
