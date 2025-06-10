package GUI.Utilities;

import Models.Route.RouteResult;

public class GUIRouteDisplayer {
    private String finalPath = "";
    static GUIRouteDisplayer instance = null;

    private GUIRouteDisplayer() {}

    public static GUIRouteDisplayer getInstance() {
        if(instance == null){
            instance = new GUIRouteDisplayer();
        }
        return instance;
    }

    public void resetFinalPath() {
        finalPath = "";
    }
    public void addToFinalPath(String stringToAdd){
        finalPath = finalPath + "\n" + stringToAdd;
    }

    public String getFinalPath(){
        return finalPath;
    }
}
