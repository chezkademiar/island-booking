package app;

import view.*;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.Path2D;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            Theme.apply();
            showApp();
        });
    }

    private static void showApp() {
        JFrame frame = new JFrame("Island Tourism & Transport Booking System");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(1100, 720);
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

        frame.add(new Header(), BorderLayout.NORTH);
        frame.add(main, BorderLayout.CENTER);
        frame.setVisible(true);
    }

    /** Painted island header: sea gradient, sun and three waves. */
    private static class Header extends JPanel {
        Header() {
            setLayout(new BorderLayout());
            setPreferredSize(new Dimension(100, 80));

            JLabel title = new JLabel("Island Tourism & Transport Booking System");
            title.setForeground(Color.WHITE);
            title.setFont(title.getFont().deriveFont(Font.BOLD, 20f));
            JLabel subtitle = new JLabel("Destinations  |  Transport  |  Routes  |  Bookings");
            subtitle.setForeground(new Color(210, 240, 244));
            subtitle.setFont(subtitle.getFont().deriveFont(12f));

            JPanel text = new JPanel();
            text.setOpaque(false);
            text.setLayout(new BoxLayout(text, BoxLayout.Y_AXIS));
            text.setBorder(BorderFactory.createEmptyBorder(8, 18, 0, 0));
            text.add(title);
            text.add(subtitle);
            add(text, BorderLayout.NORTH);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth(), h = getHeight();

            g2.setPaint(new GradientPaint(0, 0, Theme.OCEAN_DARK, w, 0, Theme.OCEAN));
            g2.fillRect(0, 0, w, h);

            g2.setColor(new Color(255, 190, 90));          // sun
            g2.fillOval(w - 130, 8, 46, 46);

            wave(g2, w, h, h - 26, 5, 0.020, 0.0, new Color(255, 255, 255, 45));
            wave(g2, w, h, h - 18, 5, 0.030, 1.5, new Color(255, 255, 255, 80));
            wave(g2, w, h, h - 9, 4, 0.025, 3.0, Theme.SAND);   // sand shore, matches the page
            g2.dispose();
        }

        private void wave(Graphics2D g2, int w, int h, int base, double amp,
                          double freq, double phase, Color color) {
            Path2D.Double p = new Path2D.Double();
            p.moveTo(0, h);
            for (int x = 0; x <= w; x += 4) {
                p.lineTo(x, base + amp * Math.sin(x * freq + phase));
            }
            p.lineTo(w, h);
            p.closePath();
            g2.setColor(color);
            g2.fill(p);
        }
    }
}
