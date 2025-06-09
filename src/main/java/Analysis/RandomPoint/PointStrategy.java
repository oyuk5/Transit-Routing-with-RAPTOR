package Analysis.RandomPoint;

import java.util.Random;

import Models.Coordinates;

public interface PointStrategy {
    public final Random random = new Random();
    public Coordinates randomPoint();
} 
