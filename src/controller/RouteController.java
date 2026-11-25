package controller;

import model.Route;
import model.RouteDAO;

import java.sql.SQLException;
import java.util.List;

public class RouteController {
    private final RouteDAO dao = new RouteDAO();

    public List<Route> list() throws SQLException {
        return dao.getOpenRoutes();
    }

    public List<String> openDestinationCodes() throws SQLException {
        return dao.getOpenDestinationCodes();
    }

    public void add(String originCode, String destinationCode, String transportType,
                    String durationText, String fareText, String status) throws SQLException {
        dao.add(build(dao.nextRouteCode(), originCode, destinationCode, transportType,
                      durationText, fareText, status));
    }

    public void update(String routeCode, String originCode, String destinationCode, String transportType,
                       String durationText, String fareText, String status) throws SQLException {
        int rows = dao.update(build(routeCode, originCode, destinationCode, transportType,
                                    durationText, fareText, status));
        if (rows == 0) {
            throw new IllegalArgumentException("That route no longer exists.");
        }
    }

    public void delete(String routeCode) throws SQLException {
        int bookings = dao.countBookings(routeCode);
        if (bookings > 0) {
            throw new IllegalArgumentException("Route " + routeCode + " has " + bookings
                    + " booking(s) and cannot be deleted.");
        }
        if (dao.delete(routeCode) == 0) {
            throw new IllegalArgumentException("That route no longer exists.");
        }
    }

    public List<Object[]> performanceReport(int month, int year) throws SQLException {
        return dao.getPerformanceReport(month, year);
    }

    // validates the input and builds the Route
    private Route build(String routeCode, String originCode, String destinationCode, String transportType,
                        String durationText, String fareText, String status) {
        if (originCode == null || destinationCode == null || transportType == null || status == null) {
            throw new IllegalArgumentException("Please choose an origin, a destination, a transport type, and a status.");
        }
        if (originCode.equals(destinationCode)) {
            throw new IllegalArgumentException("Origin and destination must be different.");
        }

        int duration;
        try {
            duration = Integer.parseInt(durationText.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Travel duration must be a whole number of minutes.");
        }
        if (duration <= 0) {
            throw new IllegalArgumentException("Travel duration must be at least 1 minute.");
        }

        double fare;
        try {
            fare = Double.parseDouble(fareText.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Base fare must be a number.");
        }

        return new Route(routeCode, originCode, destinationCode, transportType, duration, fare, status);
    }
}
