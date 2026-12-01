package view;

import controller.BookingController;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.util.List;

public class BookingStatusReportPanel extends JPanel {
    private final BookingController controller = new BookingController();

    private final DefaultTableModel tableModel = new DefaultTableModel(
            new String[]{"Status", "Route Code", "Destination", "Total Bookings", "Booking IDs"}, 0) {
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

    public BookingStatusReportPanel() {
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
            List<Object[]> rows = controller.statusReport(month, year);

            tableModel.setRowCount(0);
            int total = 0, booked = 0, completed = 0, cancelled = 0;
            for (Object[] row : rows) {
                int n = (Integer) row[3];
                total += n;
                switch ((String) row[0]) {
                    case "Booked":    booked += n;    break;
                    case "Completed": completed += n; break;
                    default:          cancelled += n; break;
                }
                tableModel.addRow(row);
            }

            summary.setText(
                "Report: Booking Status for " + monthBox.getSelectedItem() + " " + year + "\n"
              + ReportStyle.stamp() + "\n"
              + "Total bookings: " + total + " (Booked: " + booked + ", Completed: " + completed
              + ", Cancelled: " + cancelled + ")\n"
              + "Definition: counts all bookings by travel date. Booking IDs can be checked in the Bookings tab.");

            if (rows.isEmpty()) {
                JOptionPane.showMessageDialog(this, "No bookings found for that month and year.");
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Database error: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
