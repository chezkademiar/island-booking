package app;

import view.*;
import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("Island Tourism & Transport Booking System");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setSize(1000, 650);
            frame.setLocationRelativeTo(null);

            JTabbedPane records = new JTabbedPane();
            records.addTab("Destinations", new DestinationPanel());
            records.addTab("Transport", new TransportPanel());
            records.addTab("Routes", new RoutePanel());
            records.addTab("Bookings", new BookingPanel());

            JTabbedPane reports = new JTabbedPane();
            reports.addTab("Island Destination", new DestinationReportPanel());
            reports.addTab("Transport Utilization", new TransportReportPanel());
            reports.addTab("Route Performance", new RouteReportPanel());
            reports.addTab("Booking Status", new BookingStatusReportPanel());

            JTabbedPane main = new JTabbedPane();
            main.addTab("Records", records);
            main.addTab("Reports", reports);

            frame.add(main);
            frame.setVisible(true);
        });
    }
}