package model;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/** Data access for island_destination (Jacqui). Rows are {island_code, name, location, fee, status}. */
public class DestinationDAO {

    private Object[] toRow(ResultSet rs) throws SQLException {
        return new Object[]{
            rs.getString("island_code"),
            rs.getString("destination_name"),
            rs.getString("location"),
            rs.getDouble("entrance_fee"),
            rs.getString("status")
        };
    }

    public boolean exists(String code) throws SQLException {
        String sql = "SELECT 1 FROM island_destination WHERE island_code = ?";
        try (Connection con = DBConnection.get();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, code);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public void add(String code, String name, String location, double fee, String status) throws SQLException {
        String sql = "INSERT INTO island_destination "
                + "(island_code, destination_name, location, entrance_fee, status) VALUES (?, ?, ?, ?, ?)";
        try (Connection con = DBConnection.get();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, code);
            ps.setString(2, name);
            ps.setString(3, location);
            ps.setDouble(4, fee);
            ps.setString(5, status);
            ps.executeUpdate();
        }
    }

    public boolean update(String code, String name, String location, double fee, String status) throws SQLException {
        String sql = "UPDATE island_destination SET destination_name = ?, location = ?, "
                + "entrance_fee = ?, status = ? WHERE island_code = ?";
        try (Connection con = DBConnection.get();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, name);
            ps.setString(2, location);
            ps.setDouble(3, fee);
            ps.setString(4, status);
            ps.setString(5, code);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean delete(String code) throws SQLException {
        String sql = "DELETE FROM island_destination WHERE island_code = ?";
        try (Connection con = DBConnection.get();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, code);
            return ps.executeUpdate() > 0;
        }
    }

    public List<Object[]> findAll() throws SQLException {
        String sql = "SELECT * FROM island_destination ORDER BY island_code";
        List<Object[]> rows = new ArrayList<>();
        try (Connection con = DBConnection.get();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) rows.add(toRow(rs));
        }
        return rows;
    }

    /** View with filter: destinations that are Open or Closed. */
    public List<Object[]> findByStatus(String status) throws SQLException {
        String sql = "SELECT * FROM island_destination WHERE status = ? ORDER BY island_code";
        List<Object[]> rows = new ArrayList<>();
        try (Connection con = DBConnection.get();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, status);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) rows.add(toRow(rs));
            }
        }
        return rows;
    }

    /**
     * Island Destination Report: total tourists per destination for a month and year.
     * Counts Completed bookings only. Destinations with no bookings show 0 (LEFT JOIN).
     */
    public List<Object[]> touristReport(int month, int year) throws SQLException {
        String sql = "SELECT d.destination_name, COALESCE(SUM(b.number_of_pax), 0) AS total_tourists, "
                + "COALESCE(GROUP_CONCAT(b.booking_id ORDER BY b.booking_id SEPARATOR ', '), '-') AS booking_ids "
                + "FROM island_destination d "
                + "LEFT JOIN route r ON d.island_code = r.destination_code "
                + "LEFT JOIN booking b ON r.route_code = b.route_code "
                + "  AND MONTH(b.travel_date) = ? AND YEAR(b.travel_date) = ? "
                + "  AND b.status = 'Completed' "
                + "GROUP BY d.island_code, d.destination_name "
                + "ORDER BY total_tourists DESC, d.destination_name";
        List<Object[]> rows = new ArrayList<>();
        try (Connection con = DBConnection.get();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, month);
            ps.setInt(2, year);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    rows.add(new Object[]{
                        rs.getString("destination_name"),
                        rs.getInt("total_tourists"),
                        rs.getString("booking_ids")});
                }
            }
        }
        return rows;
    }
}
