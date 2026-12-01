package view;

import controller.RouteController;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.util.List;

public class RouteReportPanel extends JPanel {
    private final RouteController controller = new RouteController();

    private final DefaultTableModel tableModel = new DefaultTableModel(
            new String[]{"Route Code", "Origin", "Destination", "Total Bookings", "Total Fare Revenue", "Booking IDs"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    private final JComboBox<String> monthBox = new JComboBox<>(new String[]{
        "January", "February", "March", "April", "May", "June",
        "July", "August", "September", "October", "November", "December"});
    private final JComboBox<Integer> yearBox = new JComboBox<>();
    private final JTextArea summary = ReportStyle.summaryBox();

    public RouteReportPanel() {
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        int currentYear = LocalDate.now().getYear();
        for (int y = currentYear - 3; y <= currentYear + 3; y++) {
            yearBox.addItem(y);
        }
        yearBox.setSelectedItem(currentYear);
        monthBox.setSelectedIndex(LocalDate.now().getMonthValue() - 1);

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.add(new JLabel("Month:"));
        top.add(monthBox);
        top.add(new JLabel("Year:"));
        top.add(yearBox);
        JButton generateBtn = new JButton("Generate Report");
        top.add(generateBtn);
        add(top, BorderLayout.NORTH);

        JTable table = new JTable(tableModel);
        ReportStyle.style(table);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(summary, BorderLayout.SOUTH);

        generateBtn.addActionListener(e -> generate());
    }

    private void generate() {
        try {
            int month = monthBox.getSelectedIndex() + 1;
            int year = (Integer) yearBox.getSelectedItem();
            List<Object[]> rows = controller.performanceReport(month, year);

            tableModel.setRowCount(0);
            int totalBookings = 0;
            double totalRevenue = 0, bestRevenue = -1;
            String bestRoute = "-";
            for (Object[] row : rows) {
                totalBookings += (Integer) row[3];
                double revenue = (Double) row[4];
                totalRevenue += revenue;
                if (revenue > bestRevenue) {
                    bestRevenue = revenue;
                    bestRoute = row[0] + " (" + row[1] + " to " + row[2] + ")";
                }
                row[4] = ReportStyle.peso(revenue);
                tableModel.addRow(row);
            }

            summary.setText(
                "Report: Route Performance for " + monthBox.getSelectedItem() + " " + year + "\n"
              + ReportStyle.stamp() + "\n"
              + "Routes with bookings: " + rows.size() + " | Total bookings: " + totalBookings
              + " | Total revenue: " + ReportStyle.peso(totalRevenue) + "\n"
              + "Top route by revenue: " + bestRoute + "\n"
              + "Definition: Total Bookings counts all statuses. Revenue excludes Cancelled bookings.");

            if (rows.isEmpty()) {
                JOptionPane.showMessageDialog(this, "No bookings found for that month and year.");
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Database error: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
