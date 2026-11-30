package model;

public class Transport {
    private final int transportId;
    private final String transportType;
    private final int capacity;
    private final String driverName;
    private final String status;

    public Transport(int transportId, String transportType, int capacity,
                     String driverName, String status) {
        this.transportId = transportId;
        this.transportType = transportType;
        this.capacity = capacity;
        this.driverName = driverName;
        this.status = status;
    }

    public int getTransportId()    { return transportId; }
    public String getTransportType(){ return transportType; }
    public int getCapacity()       { return capacity; }
    public String getDriverName()    { return driverName; }
    public String getStatus()        { return status; }
}