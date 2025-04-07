package models;

import java.util.Scanner;

class Coordinates {

    private double startX;
    private double startY;
    private double endX;
    private double endY; 
    Object[] start;
    Object[] end;
    private Scanner scanner = new Scanner(System.in);

    public Coordinates (Object start[], Object end[]) {
        Data();
        this.startX = startX;
        this.startY = startY;
        this.endX = endX;
        this.endY = endY;
        storage(start, this.startX, this.startY);
        storage(end, this.endX, this.endY);
    }

    public void Data(){
        startX = check("Input starting coordinate X:");
        startY = check("Input starting coordinate Y:");
        endX = check("Input ending coordinate X:");
        endY = check("Input ending coordinate Y:");
    }

    public void storage (Object p[], double px, double py)
    {
        p[0] = px;
        p[1] = py;
    }

    public double check (String text){
        double numb = 0;
        boolean block = true;
        System.out.println(text);
        while(block){
            String input = scanner.nextLine();
            if(GoodInput(input))
            {
                numb = Double.parseDouble(input);
                block = false;
            }
            else{
                System.out.println("Not a coordinate;Try again:");
            }
        }
        return numb;
    }


    public boolean GoodInput(String input){
        try {
            Double.parseDouble(input);
        } catch (NumberFormatException e) {
            return false;
        }
        return true;
    }

    
}