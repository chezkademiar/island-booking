package controller;

import java.sql.SQLException;
import java.util.List;
import model.Route;
import model.RouteDAO;

public class RouteController {
    private final RouteDAO dao = new RouteDAO();

    public List<Route> list(String status) throws SQLException {
        return dao.getOpenRoutes(status);
    }

    public List<String> openDestinationCodes() throws SQLException {
        return dao.getOpenDestinationCodes();
    }

    //returns the generated route code
    public String add(String originCode, String destinationCode, String transportType,
                      String durationText, String fareText, String status) throws SQLException {
        String code = dao.nextRouteCode();
        Route route = build(code, originCode, destinationCode, transportType, durationText, fareText, status);
        ensureBothDestinationsOpen(originCode, destinationCode);
        dao.add(route);
        return code;
    }

    public void update(String routeCode, String originCode, String destinationCode, String transportType,
                       String durationText, String fareText, String status) throws SQLException {
        Route route = build(routeCode, originCode, destinationCode, transportType,
                            durationText, fareText, status);
        ensureBothDestinationsOpen(originCode, destinationCode);
        int rows = dao.update(route);
        if (rows == 0) {
            throw new IllegalArgumentException("That route no longer exists.");
        }
    }

    private void ensureBothDestinationsOpen(String originCode, String destinationCode) throws SQLException {
        if (!dao.isDestinationOpen(originCode) || !dao.isDestinationOpen(destinationCode)) {
            throw new IllegalArgumentException("Both origin and destination must be Open.");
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

    //validates the input and builds the Route
    private Route build(String routeCode, String originCode, String destinationCode, String transportType,
                        String durationText, String fareText, String status) {
        if (originCode == null || destinationCode == null || transportType == null || status == null) {
            throw new IllegalArgumentException("Please choose an origin, a destination, a transport type, and a status.");
        }
        if (originCode.equals(destinationCode)) {
            throw new IllegalArgumentException("Origin and destination must be different.");
        }
        if (durationText.trim().isEmpty() || fareText.trim().isEmpty()) {
            throw new IllegalArgumentException("Please fill in all fields marked with *.");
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
            throw new IllegalArgumentException("Base fare must be a number, for example 1500.00.");
        }
        if (!(fare > 0)) {
            throw new IllegalArgumentException("Base fare must be greater than 0.");
        }

        return new Route(routeCode, originCode, destinationCode, transportType, duration, fare, status);
    }
}
