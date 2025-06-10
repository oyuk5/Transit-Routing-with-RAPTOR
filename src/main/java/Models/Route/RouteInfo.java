package Models.Route;

import java.util.Map;

public class RouteInfo {
    private String operator;
    private String shortName;
    private String longName;
    private String headSign;

    public RouteInfo(String operator, String shortName, String longName, String headSign) {
        this.operator = operator;
        this.shortName = shortName;
        this.longName = longName;
        this.headSign = headSign;
    }


    public  Map<String, Object> toJSON() {
        return Map.of(
                "operator", operator,
                "shortName", shortName,
                "longName", longName,
                "headSign", headSign
        );
    }

    public  String toString() {
        return (
                "operator" + operator 
                + ", shortName: " + shortName
                + ", longName: " + longName
                + ", headSign" + headSign
        );
    }

    public String getShortname(){
        return shortName;
    }
    public String getHeadSign(){
        return headSign;
    }
}
