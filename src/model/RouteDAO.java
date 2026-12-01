package model;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class RouteDAO {

    private Route fromRow(ResultSet rs) throws SQLException {
        return new Route(
            rs.getString("route_code"),
            rs.getString("origin_code"),
            rs.getString("destination_code"),
            rs.getString("transport_type"),
            rs.getInt("travel_duration"),
            rs.getDouble("base_fare"),
            rs.getString("status"));
    }

    //only routes where both ends are Open destinations, filtered by route status
    public List<Route> getOpenRoutes(String status) throws SQLException {
        List<Route> list = new ArrayList<>();
        boolean filter = status != null && !status.equals("All");
        String sql = "SELECT r.* FROM route r "
                   + "JOIN island_destination o ON r.origin_code = o.island_code "
                   + "JOIN island_destination d ON r.destination_code = d.island_code "
                   + "WHERE o.status = 'Open' AND d.status = 'Open' "
                   + (filter ? "AND r.status = ? " : "")
                   + "ORDER BY r.route_code";
        try (Connection c = DBConnection.get();
             PreparedStatement ps = c.prepareStatement(sql)) {
            if (filter) {
                ps.setString(1, status);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(fromRow(rs));
                }
            }
        }
        return list;
    }

    //drop-down data: Open destinations as "CODE" values
    public List<String> getOpenDestinationCodes() throws SQLException {
        List<String> list = new ArrayList<>();
        String sql = "SELECT island_code FROM island_destination WHERE status = 'Open' ORDER BY island_code";
        try (Connection c = DBConnection.get();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(rs.getString(1));
            }
        }
        return list;
    }

    public boolean isDestinationOpen(String islandCode) throws SQLException {
        String sql = "SELECT status FROM island_destination WHERE island_code = ?";
        try (Connection c = DBConnection.get();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, islandCode);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && "Open".equalsIgnoreCase(rs.getString("status"));
            }
        }
    }

    //next route code in the R001, R002, ... pattern
    public String nextRouteCode() throws SQLException {
        String sql = "SELECT COALESCE(MAX(CAST(SUBSTRING(route_code, 2) AS UNSIGNED)), 0) FROM route";
        try (Connection c = DBConnection.get();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            rs.next();
            return String.format("R%03d", rs.getInt(1) + 1);
        }
    }

    public int countBookings(String routeCode) throws SQLException {
        String sql = "SELECT COUNT(*) FROM booking WHERE route_code = ?";
        try (Connection c = DBConnection.get();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, routeCode);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    //add, update, delete
    public void add(Route r) throws SQLException {
        String sql = "INSERT INTO route (route_code, origin_code, destination_code, transport_type, "
                   + "travel_duration, base_fare, status) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection c = DBConnection.get();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, r.getRouteCode());
            ps.setString(2, r.getOriginCode());
            ps.setString(3, r.getDestinationCode());
            ps.setString(4, r.getTransportType());
            ps.setInt(5, r.getTravelDuration());
            ps.setDouble(6, r.getBaseFare());
            ps.setString(7, r.getStatus());
            ps.executeUpdate();
        }
    }

    public int update(Route r) throws SQLException {
        String sql = "UPDATE route SET origin_code = ?, destination_code = ?, transport_type = ?, "
                   + "travel_duration = ?, base_fare = ?, status = ? WHERE route_code = ?";
        try (Connection c = DBConnection.get();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, r.getOriginCode());
            ps.setString(2, r.getDestinationCode());
            ps.setString(3, r.getTransportType());
            ps.setInt(4, r.getTravelDuration());
            ps.setDouble(5, r.getBaseFare());
            ps.setString(6, r.getStatus());
            ps.setString(7, r.getRouteCode());
            return ps.executeUpdate();
        }
    }

    public int delete(String routeCode) throws SQLException {
        String sql = "DELETE FROM route WHERE route_code = ?";
        try (Connection c = DBConnection.get();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, routeCode);
            return ps.executeUpdate();
        }
    }

    //bookings and revenue per route for a month and year
    //total bookings counts every status; revenue excludes cancelled bookings
    //routes with no bookings in the month are not listed
    public List<Object[]> getPerformanceReport(int month, int year) throws SQLException {
        List<Object[]> rows = new ArrayList<>();
        String sql = "SELECT r.route_code, r.origin_code, r.destination_code, "
                   + "COUNT(*) AS total_bookings, "
                   + "COALESCE(SUM(CASE WHEN b.status <> 'Cancelled' THEN b.total_fare ELSE 0 END), 0) AS revenue, "
                   + "GROUP_CONCAT(b.booking_id ORDER BY b.booking_id SEPARATOR ', ') AS booking_ids "
                   + "FROM booking b "
                   + "JOIN route r ON b.route_code = r.route_code "
                   + "WHERE MONTH(b.travel_date) = ? AND YEAR(b.travel_date) = ? "
                   + "GROUP BY r.route_code, r.origin_code, r.destination_code "
                   + "ORDER BY r.route_code";
        try (Connection c = DBConnection.get();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, month);
            ps.setInt(2, year);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    rows.add(new Object[]{
                        rs.getString("route_code"),
                        rs.getString("origin_code"),
                        rs.getString("destination_code"),
                        rs.getInt("total_bookings"),
                        rs.getDouble("revenue"),
                        rs.getString("booking_ids")});
                }
            }
        }
        return rows;
    }
}
