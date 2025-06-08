package Analysis.RandomPoint;

import java.util.List;

import Models.Coordinates;
import Models.Stop;

public abstract class RandomStopStrategy implements PointStrategy {

    protected List<Stop> stoplist;

    public RandomStopStrategy(List<Stop> stoplist){
        this.stoplist = stoplist;
    }

    public Stop randomStop(){
        return stoplist.get(random.nextInt(stoplist.size()));
    }

    public abstract Coordinates randomPoint();

}
