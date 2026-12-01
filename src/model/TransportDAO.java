package model;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class TransportDAO {

    private Transport fromRow(ResultSet rs) throws SQLException {
        return new Transport(
            rs.getInt("transport_id"),
            rs.getString("transport_type"),
            rs.getInt("capacity"),
            rs.getString("driver_name"),
            rs.getString("status")
        );
    }

    public List<Transport> getAll() throws SQLException {
        return query("SELECT * FROM transport ORDER BY transport_id", null);
    }

    public List<Transport> getByStatus(String status) throws SQLException {
        return query("SELECT * FROM transport WHERE status = ? ORDER BY transport_id", status);
    }

    private List<Transport> query(String sql, String param) throws SQLException {
        List<Transport> list = new ArrayList<>();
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

    public void add(Transport t) throws SQLException {
        String sql = "INSERT INTO transport (transport_type, capacity, driver_name, status) "
                   + "VALUES (?, ?, ?, ?)";
        try (Connection c = DBConnection.get();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, t.getTransportType());
            ps.setInt(2, t.getCapacity());
            ps.setString(3, t.getDriverName());
            ps.setString(4, t.getStatus());
            ps.executeUpdate();
        }
    }

    public int update(Transport t) throws SQLException {
        String sql = "UPDATE transport SET transport_type = ?, capacity = ?, "
                   + "driver_name = ?, status = ? WHERE transport_id = ?";
        try (Connection c = DBConnection.get();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, t.getTransportType());
            ps.setInt(2, t.getCapacity());
            ps.setString(3, t.getDriverName());
            ps.setString(4, t.getStatus());
            ps.setInt(5, t.getTransportId());
            return ps.executeUpdate();
        }
    }

    public int delete(int transportId) throws SQLException {
        String sql = "DELETE FROM transport WHERE transport_id = ?";
        try (Connection c = DBConnection.get();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, transportId);
            return ps.executeUpdate();
        }
    }

    // Completed bookings and total passengers per transport for [startDate, endDate]
    public List<Object[]> getUtilizationReport(LocalDate startDate, LocalDate endDate) throws SQLException {
        List<Object[]> rows = new ArrayList<>();
        String sql = "SELECT t.transport_id, t.transport_type, t.driver_name, t.capacity, "
                   + "COUNT(b.booking_id) AS completed_bookings, "
                   + "COALESCE(SUM(b.number_of_pax), 0) AS total_passengers, "
                   + "COALESCE(GROUP_CONCAT(b.booking_id ORDER BY b.booking_id SEPARATOR ', '), '-') AS booking_ids "
                   + "FROM transport t "
                   + "LEFT JOIN booking b ON t.transport_id = b.transport_id "
                   + "  AND b.status = 'Completed' "
                   + "  AND b.travel_date BETWEEN ? AND ? "
                   + "GROUP BY t.transport_id, t.transport_type, t.driver_name, t.capacity "
                   + "ORDER BY t.transport_id";
        try (Connection c = DBConnection.get();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(startDate));
            ps.setDate(2, Date.valueOf(endDate));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    rows.add(new Object[]{
                        rs.getInt("transport_id"),
                        rs.getString("transport_type"),
                        rs.getString("driver_name"),
                        rs.getInt("capacity"),
                        rs.getInt("completed_bookings"),
                        rs.getInt("total_passengers"),
                        rs.getString("booking_ids")
                    });
                }
            }
        }
        return rows;
    }
}
