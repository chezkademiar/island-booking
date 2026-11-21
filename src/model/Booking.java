package model;

import java.time.LocalDate;
import java.time.LocalTime;

public class Booking {
    private final int bookingId;
    private final String routeCode;
    private final int transportId;
    private final LocalDate travelDate;
    private final LocalTime departureTime;
    private final int numberOfPax;
    private final double totalFare;
    private final String status;

    public Booking(int bookingId, String routeCode, int transportId, LocalDate travelDate,
                   LocalTime departureTime, int numberOfPax, double totalFare, String status) {
        this.bookingId = bookingId;
        this.routeCode = routeCode;
        this.transportId = transportId;
        this.travelDate = travelDate;
        this.departureTime = departureTime;
        this.numberOfPax = numberOfPax;
        this.totalFare = totalFare;
        this.status = status;
    }

    public int getBookingId()           { return bookingId; }
    public String getRouteCode()        { return routeCode; }
    public int getTransportId()         { return transportId; }
    public LocalDate getTravelDate()    { return travelDate; }
    public LocalTime getDepartureTime() { return departureTime; }
    public int getNumberOfPax()         { return numberOfPax; }
    public double getTotalFare()        { return totalFare; }
    public String getStatus()           { return status; }
}