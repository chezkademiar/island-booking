package model;

import java.sql.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

public class BookingDAO {

    private Booking fromRow(ResultSet rs) throws SQLException {
        return new Booking(
            rs.getInt("booking_id"),
            rs.getString("route_code"),
            rs.getInt("transport_id"),
            rs.getDate("travel_date").toLocalDate(),
            rs.getTime("departure_time").toLocalTime(),
            rs.getInt("number_of_pax"),
            rs.getDouble("total_fare"),
            rs.getString("status"));
    }

    // ---------- list and filter ----------
    public List<Booking> getAll() throws SQLException {
        return query("SELECT * FROM booking ORDER BY travel_date, departure_time", null);
    }

    public List<Booking> getByStatus(String status) throws SQLException {
        return query("SELECT * FROM booking WHERE status = ? ORDER BY travel_date, departure_time", status);
    }

    private List<Booking> query(String sql, String param) throws SQLException {
        List<Booking> list = new ArrayList<>();
        try (Connection c = DBConnection.get();
             PreparedStatement ps = c.prepareStatement(sql)) {
            if (param != null) {
                ps.setString(1, param);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(fromRow(rs));
                }
            }
        }
        return list;
    }

    // one booking by id, or null if it does not exist
    public Booking getById(int bookingId) throws SQLException {
        String sql = "SELECT * FROM booking WHERE booking_id = ?";
        try (Connection c = DBConnection.get();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, bookingId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? fromRow(rs) : null;
            }
        }
    }

    // ---------- drop-down data ----------
    public List<String> getRouteCodes() throws SQLException {
        List<String> list = new ArrayList<>();
        String sql = "SELECT route_code FROM route ORDER BY route_code";
        try (Connection c = DBConnection.get();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(rs.getString(1));
            }
        }
        return list;
    }

    public List<Integer> getTransportIds() throws SQLException {
        List<Integer> list = new ArrayList<>();
        String sql = "SELECT transport_id FROM transport ORDER BY transport_id";
        try (Connection c = DBConnection.get();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(rs.getInt(1));
            }
        }
        return list;
    }

    // ---------- values needed by the business rules ----------
    public double getBaseFare(String routeCode) throws SQLException {
        String sql = "SELECT base_fare FROM route WHERE route_code = ?";
        try (Connection c = DBConnection.get();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, routeCode);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getDouble(1);
                }
            }
        }
        throw new SQLException("Route not found: " + routeCode);
    }

    public int getCapacity(int transportId) throws SQLException {
        String sql = "SELECT capacity FROM transport WHERE transport_id = ?";
        try (Connection c = DBConnection.get();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, transportId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }
        throw new SQLException("Transport not found: " + transportId);
    }

    // returns {route status, route transport type, origin status, destination status}
    public String[] getRouteInfo(String routeCode) throws SQLException {
        String sql = "SELECT r.status, r.transport_type, o.status, d.status "
                   + "FROM route r "
                   + "JOIN island_destination o ON r.origin_code = o.island_code "
                   + "JOIN island_destination d ON r.destination_code = d.island_code "
                   + "WHERE r.route_code = ?";
        try (Connection c = DBConnection.get();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, routeCode);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new String[]{rs.getString(1), rs.getString(2),
                                        rs.getString(3), rs.getString(4)};
                }
            }
        }
        throw new SQLException("Route not found: " + routeCode);
    }

    // returns {transport type, transport status}
    public String[] getTransportInfo(int transportId) throws SQLException {
        String sql = "SELECT transport_type, status FROM transport WHERE transport_id = ?";
        try (Connection c = DBConnection.get();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, transportId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new String[]{rs.getString(1), rs.getString(2)};
                }
            }
        }
        throw new SQLException("Transport not found: " + transportId);
    }

    // passengers already Booked on this transport at this date and time
    // (excludeBookingId lets an update ignore the booking being edited)
    public int getBookedPax(int transportId, LocalDate date, LocalTime time, int excludeBookingId) throws SQLException {
        String sql = "SELECT COALESCE(SUM(number_of_pax), 0) FROM booking "
                   + "WHERE transport_id = ? AND travel_date = ? AND departure_time = ? "
                   + "AND status = 'Booked' AND booking_id <> ?";
        try (Connection c = DBConnection.get();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, transportId);
            ps.setDate(2, Date.valueOf(date));
            ps.setTime(3, Time.valueOf(time));
            ps.setInt(4, excludeBookingId);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    // is this transport already Booked at this date and time on a different route?
    public boolean hasOtherRouteBooked(int transportId, LocalDate date, LocalTime time,
                                       String routeCode, int excludeBookingId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM booking WHERE transport_id = ? AND travel_date = ? "
                   + "AND departure_time = ? AND status = 'Booked' AND route_code <> ? AND booking_id <> ?";
        try (Connection c = DBConnection.get();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, transportId);
            ps.setDate(2, Date.valueOf(date));
            ps.setTime(3, Time.valueOf(time));
            ps.setString(4, routeCode);
            ps.setInt(5, excludeBookingId);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1) > 0;
            }
        }
    }

    // ---------- add, update, delete ----------
    public void add(Booking b) throws SQLException {
        String sql = "INSERT INTO booking (route_code, transport_id, travel_date, departure_time, "
                   + "number_of_pax, total_fare, status) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection c = DBConnection.get();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, b.getRouteCode());
            ps.setInt(2, b.getTransportId());
            ps.setDate(3, Date.valueOf(b.getTravelDate()));
            ps.setTime(4, Time.valueOf(b.getDepartureTime()));
            ps.setInt(5, b.getNumberOfPax());
            ps.setDouble(6, b.getTotalFare());
            ps.setString(7, b.getStatus());
            ps.executeUpdate();
        }
    }

    public int update(Booking b) throws SQLException {
        String sql = "UPDATE booking SET route_code = ?, transport_id = ?, travel_date = ?, "
                   + "departure_time = ?, number_of_pax = ?, total_fare = ?, status = ? "
                   + "WHERE booking_id = ?";
        try (Connection c = DBConnection.get();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, b.getRouteCode());
            ps.setInt(2, b.getTransportId());
            ps.setDate(3, Date.valueOf(b.getTravelDate()));
            ps.setTime(4, Time.valueOf(b.getDepartureTime()));
            ps.setInt(5, b.getNumberOfPax());
            ps.setDouble(6, b.getTotalFare());
            ps.setString(7, b.getStatus());
            ps.setInt(8, b.getBookingId());
            return ps.executeUpdate();
        }
    }

    public int delete(int bookingId) throws SQLException {
        String sql = "DELETE FROM booking WHERE booking_id = ?";
        try (Connection c = DBConnection.get();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, bookingId);
            return ps.executeUpdate();
        }
    }

    // ---------- report: bookings per status for a month and year ----------
    public List<Object[]> getStatusReport(int month, int year) throws SQLException {
        List<Object[]> rows = new ArrayList<>();
        String sql = "SELECT b.status, r.route_code, d.destination_name, COUNT(*) AS total_bookings, "
                   + "GROUP_CONCAT(b.booking_id ORDER BY b.booking_id SEPARATOR ', ') AS booking_ids "
                   + "FROM booking b "
                   + "JOIN route r ON b.route_code = r.route_code "
                   + "JOIN island_destination d ON r.destination_code = d.island_code "
                   + "WHERE MONTH(b.travel_date) = ? AND YEAR(b.travel_date) = ? "
                   + "GROUP BY b.status, r.route_code, d.destination_name "
                   + "ORDER BY b.status, r.route_code";
        try (Connection c = DBConnection.get()) {
            // GROUP_CONCAT stops at 1024 characters by default, which would cut off long ID lists
            try (Statement st = c.createStatement()) {
                st.execute("SET SESSION group_concat_max_len = 1000000");
            }
            try (PreparedStatement ps = c.prepareStatement(sql)) {
                ps.setInt(1, month);
                ps.setInt(2, year);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        rows.add(new Object[]{
                            rs.getString("status"),
                            rs.getString("route_code"),
                            rs.getString("destination_name"),
                            rs.getInt("total_bookings"),
                            rs.getString("booking_ids")});
                    }
                }
            }
        }
        return rows;
    }
}
