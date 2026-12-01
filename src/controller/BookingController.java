package controller;

import model.Booking;
import model.BookingDAO;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.List;

public class BookingController {
    public static final String BOOKED = "Booked";
    public static final String COMPLETED = "Completed";
    public static final String CANCELLED = "Cancelled";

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

    // only Booked bookings can be deleted; Completed and Cancelled are final records that the reports count
    public void delete(int bookingId) throws SQLException {
        Booking b = dao.getById(bookingId);
        if (b == null) {
            throw new IllegalArgumentException("That booking no longer exists.");
        }
        if (!is(b.getStatus(), BOOKED)) {
            throw new IllegalArgumentException("A " + b.getStatus().toLowerCase()
                    + " booking is a final record and cannot be deleted. Only Booked bookings can be deleted.");
        }
        if (dao.delete(bookingId) == 0) {
            throw new IllegalArgumentException("That booking no longer exists.");
        }
    }

    public List<Object[]> statusReport(int month, int year) throws SQLException {
        return dao.getStatusReport(month, year);
    }

    private static boolean is(String a, String b) {
        return a != null && a.trim().equalsIgnoreCase(b);
    }

    // validates the input, applies every rule, and builds the Booking
    private Booking build(int bookingId, String routeCode, Integer transportId, String dateText,
                          String timeText, String paxText, String status) throws SQLException {
        // ---- 1. required fields and formats ----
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

        // ---- 2. the existing booking (for updates) ----
        Booking old = null;
        if (bookingId > 0) {
            old = dao.getById(bookingId);
            if (old == null) {
                throw new IllegalArgumentException("That booking no longer exists.");
            }
            // Completed and Cancelled are final: they cannot be modified at all
            boolean wasFinal = is(old.getStatus(), COMPLETED) || is(old.getStatus(), CANCELLED);
            if (wasFinal) {
                throw new IllegalArgumentException("A " + old.getStatus().toLowerCase()
                        + " booking is final and cannot be modified.");
            }
        }

        // ---- 3. route and transport rules (apply to every status) ----
        String[] route = dao.getRouteInfo(routeCode);           // {status, type, origin status, destination status}
        String[] transport = dao.getTransportInfo(transportId); // {type, status}
        int capacity = dao.getCapacity(transportId);

        if (!route[1].equalsIgnoreCase(transport[0])) {
            throw new IllegalArgumentException("Transport type mismatch: route " + routeCode + " needs a "
                    + route[1] + ", but transport " + transportId + " is a " + transport[0] + ".");
        }
        if (pax > capacity) {
            throw new IllegalArgumentException("Pax (" + pax + ") is more than the transport's capacity ("
                    + capacity + ").");
        }

        // ---- 4. status rules ----
        LocalDateTime departure = LocalDateTime.of(date, time);
        LocalDateTime now = LocalDateTime.now();

        if (is(status, COMPLETED) && departure.isAfter(now)) {
            throw new IllegalArgumentException("A booking cannot be Completed before its travel date and time.");
        }

        if (is(status, BOOKED)) {
            // new or changed Booked bookings cannot be in the past
            // (an old Booked booking can still be edited if its date, time and status are unchanged)
            boolean newOrChanged = old == null
                    || !old.getTravelDate().equals(date)
                    || !old.getDepartureTime().equals(time)
                    || !is(old.getStatus(), BOOKED);
            if (departure.isBefore(now) && newOrChanged) {
                throw new IllegalArgumentException("A Booked booking cannot be in the past. "
                        + "Use Completed or Cancelled for past trips.");
            }
            if (!is(route[0], "Active") || !is(route[2], "Open") || !is(route[3], "Open")) {
                throw new IllegalArgumentException("Route " + routeCode + " cannot be booked: it is Inactive "
                        + "or connects to a Closed island.");
            }
            if (is(transport[1], "Maintenance")) {
                throw new IllegalArgumentException("Transport " + transportId
                        + " is under Maintenance and cannot take new bookings.");
            }
            // one vehicle cannot be on two different routes at the same date and time
            if (dao.hasOtherRouteBooked(transportId, date, time, routeCode, bookingId)) {
                throw new IllegalArgumentException("Transport " + transportId + " is already booked on a "
                        + "different route at that date and time.");
            }
            // capacity: only Booked bookings count against the transport
            int alreadyBooked = dao.getBookedPax(transportId, date, time, bookingId);
            if (alreadyBooked + pax > capacity) {
                throw new IllegalArgumentException("Not enough capacity. Transport capacity: " + capacity
                        + ", already booked at that date and time: " + alreadyBooked + ".");
            }
        }

        // ---- 5. total fare = base fare x pax (kept as is if route and pax did not change) ----
        double totalFare;
        if (old != null && old.getRouteCode().equals(routeCode) && old.getNumberOfPax() == pax) {
            totalFare = old.getTotalFare();
        } else {
            totalFare = BigDecimal.valueOf(dao.getBaseFare(routeCode))
                    .multiply(BigDecimal.valueOf(pax))
                    .setScale(2, RoundingMode.HALF_UP)
                    .doubleValue();
        }
        return new Booking(bookingId, routeCode, transportId, date, time, pax, totalFare, status);
    }
}
