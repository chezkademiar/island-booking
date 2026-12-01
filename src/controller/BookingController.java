package controller;

import model.Booking;
import model.BookingDAO;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.List;

public class BookingController {
    private final BookingDAO dao = new BookingDAO();

    public List<Booking> list(String status) throws SQLException {
        if (status == null || status.equals("All")) {
            return dao.getAll();
        }
        return dao.getByStatus(status);
    }

    public List<String> routeCodes() throws SQLException {
        return dao.getRouteCodes();
    }

    public List<Integer> transportIds() throws SQLException {
        return dao.getTransportIds();
    }

    public void add(String routeCode, Integer transportId, String dateText,
                    String timeText, String paxText, String status) throws SQLException {
        dao.add(build(-1, routeCode, transportId, dateText, timeText, paxText, status));
    }

    public void update(int bookingId, String routeCode, Integer transportId, String dateText,
                       String timeText, String paxText, String status) throws SQLException {
        int rows = dao.update(build(bookingId, routeCode, transportId, dateText, timeText, paxText, status));
        if (rows == 0) {
            throw new IllegalArgumentException("That booking no longer exists.");
        }
    }

    public void delete(int bookingId) throws SQLException {
        if (dao.delete(bookingId) == 0) {
            throw new IllegalArgumentException("That booking no longer exists.");
        }
    }

    public List<Object[]> statusReport(int month, int year) throws SQLException {
        return dao.getStatusReport(month, year);
    }

    // validates the input, applies the rules, and builds the Booking
    private Booking build(int bookingId, String routeCode, Integer transportId, String dateText,
                          String timeText, String paxText, String status) throws SQLException {
        if (routeCode == null || transportId == null || status == null) {
            throw new IllegalArgumentException("Please choose a route, a transport, and a status.");
        }
        if (dateText == null || dateText.trim().isEmpty()) {
            throw new IllegalArgumentException("Travel date is required (example: 2026-12-01).");
        }
        if (timeText == null || timeText.trim().isEmpty()) {
            throw new IllegalArgumentException("Departure time is required (example: 08:00).");
        }
        if (paxText == null || paxText.trim().isEmpty()) {
            throw new IllegalArgumentException("Number of pax is required.");
        }

        LocalDate date;
        try {
            date = LocalDate.parse(dateText.trim());
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Travel date must be in the format yyyy-MM-dd (example: 2026-12-01).");
        }

        LocalTime time;
        try {
            time = LocalTime.parse(timeText.trim());
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Departure time must be in the format HH:mm (example: 08:00).");
        }

        int pax;
        try {
            pax = Integer.parseInt(paxText.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Number of pax must be a whole number.");
        }
        if (pax <= 0) {
            throw new IllegalArgumentException("Number of pax must be at least 1.");
        }

        // route and transport rules
        String[] route = dao.getRouteInfo(routeCode);          // {status, type, origin status, destination status}
        String[] transport = dao.getTransportInfo(transportId); // {type, status}

        if (!route[1].equals(transport[0])) {
            throw new IllegalArgumentException("Transport type mismatch: route " + routeCode + " needs a "
                    + route[1] + ", but transport " + transportId + " is a " + transport[0] + ".");
        }

        if (status.equals("Booked")) {
            if (!route[0].equals("Active") || !route[2].equals("Open") || !route[3].equals("Open")) {
                throw new IllegalArgumentException("Route " + routeCode + " cannot be booked: it is Inactive "
                        + "or connects to a Closed island.");
            }
            if (transport[1].equals("Maintenance")) {
                throw new IllegalArgumentException("Transport " + transportId
                        + " is under Maintenance and cannot take new bookings.");
            }

            // capacity rule: only Booked bookings count against the transport's capacity
            int capacity = dao.getCapacity(transportId);
            int alreadyBooked = dao.getBookedPax(transportId, date, time, bookingId);
            if (alreadyBooked + pax > capacity) {
                throw new IllegalArgumentException("Not enough capacity. Transport capacity: " + capacity
                        + ", already booked at that date and time: " + alreadyBooked + ".");
            }
        }

        double totalFare = dao.getBaseFare(routeCode) * pax;   // total fare = base fare x pax
        return new Booking(bookingId, routeCode, transportId, date, time, pax, totalFare, status);
    }
}
