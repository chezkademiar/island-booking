package controller;

import model.Transport;
import model.TransportDAO;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;

public class TransportController {
    private final TransportDAO dao = new TransportDAO();

    public List<Transport> list(String status) throws SQLException {
        if (status == null || status.equals("All")) {
            return dao.getAll();
        }
        return dao.getByStatus(status);
    }

    public void add(String typeText, String capacityText, String driverText, String status) throws SQLException {
        dao.add(build(-1, typeText, capacityText, driverText, status));
    }

    public void update(int transportId, String typeText, String capacityText,
                       String driverText, String status) throws SQLException {
        int rows = dao.update(build(transportId, typeText, capacityText, driverText, status));
        if (rows == 0) {
            throw new IllegalArgumentException("That transport record no longer exists.");
        }
    }

    public void delete(int transportId) throws SQLException {
        try {
            if (dao.delete(transportId) == 0) {
                throw new IllegalArgumentException("That transport record no longer exists.");
            }
        } catch (SQLException ex) {
            // Foreign key restriction when referenced by booking rows
            if ("23000".equals(ex.getSQLState()) || ex.getErrorCode() == 1451) {
                throw new IllegalArgumentException("Cannot delete transport because it is referenced by existing bookings.");
            }
            throw ex;
        }
    }

    public List<Object[]> utilizationReport(String startDateText, String endDateText) throws SQLException {
        LocalDate startDate;
        try {
            startDate = LocalDate.parse(startDateText.trim());
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Start date must be in yyyy-MM-dd format (example: 2026-10-01).");
        }

        LocalDate endDate;
        try {
            endDate = LocalDate.parse(endDateText.trim());
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("End date must be in yyyy-MM-dd format (example: 2026-10-31).");
        }

        if (endDate.isBefore(startDate)) {
            throw new IllegalArgumentException("End date cannot be earlier than start date.");
        }

        return dao.getUtilizationReport(startDate, endDate);
    }

    private Transport build(int transportId, String typeText, String capacityText,
                            String driverText, String status) {
        String type = typeText == null ? "" : typeText.trim();
        String driver = driverText == null ? "" : driverText.trim();

        if (type.isEmpty()) {
            throw new IllegalArgumentException("Transport type is required (e.g., Boat, Speedboat, Ferry).");
        }
        if (driver.isEmpty()) {
            throw new IllegalArgumentException("Driver name is required.");
        }
        if (status == null || status.isBlank()) {
            throw new IllegalArgumentException("Please select a transport status.");
        }

        int capacity;
        try {
            capacity = Integer.parseInt(capacityText.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Capacity must be a whole number.");
        }
        if (capacity <= 0) {
            throw new IllegalArgumentException("Capacity must be at least 1.");
        }

        return new Transport(transportId, type, capacity, driver, status);
    }
}