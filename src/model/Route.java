package model;

public class Route {
    private final String routeCode;
    private final String originCode;
    private final String destinationCode;
    private final String transportType;
    private final int travelDuration;
    private final double baseFare;
    private final String status;

    public Route(String routeCode, String originCode, String destinationCode,
                 String transportType, int travelDuration, double baseFare, String status) {
        this.routeCode = routeCode;
        this.originCode = originCode;
        this.destinationCode = destinationCode;
        this.transportType = transportType;
        this.travelDuration = travelDuration;
        this.baseFare = baseFare;
        this.status = status;
    }

    public String getRouteCode()       { return routeCode; }
    public String getOriginCode()      { return originCode; }
    public String getDestinationCode() { return destinationCode; }
    public String getTransportType()   { return transportType; }
    public int getTravelDuration()     { return travelDuration; }
    public double getBaseFare()        { return baseFare; }
    public String getStatus()          { return status; }
}
