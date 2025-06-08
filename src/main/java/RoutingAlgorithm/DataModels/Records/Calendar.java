package RoutingAlgorithm.DataModels.Records;

public record Calendar(
    String serviceId,
    boolean monday,
    boolean tuesday,
    boolean wednesday,
    boolean thursday,
    boolean friday,
    boolean saturday,
    boolean sunday
) {}