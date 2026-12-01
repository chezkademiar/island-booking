package view;

import controller.TransportController;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.util.List;

public class TransportReportPanel extends JPanel {
    private final TransportController controller = new TransportController();

    private final DefaultTableModel tableModel = new DefaultTableModel(
            new String[]{"Transport ID", "Type", "Driver", "Capacity", "Completed Bookings",
                         "Total Passengers", "Completed Booking IDs"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    private final JSpinner startSpinner = Ui.dateSpinner();
    private final JSpinner endSpinner = Ui.dateSpinner();
    private final JTextArea summary = ReportStyle.summaryBox();

    public TransportReportPanel() {
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        LocalDate today = LocalDate.now();
        Ui.setDate(startSpinner, today.withDayOfMonth(1));
        Ui.setDate(endSpinner, today);

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.add(new JLabel("From*:"));
        top.add(startSpinner);
        top.add(new JLabel("To*:"));
        top.add(endSpinner);
        JButton generateBtn = new JButton("Generate Report");
        top.add(generateBtn);
        top.add(Ui.hint("click year, month or day, then use the arrows"));
        add(top, BorderLayout.NORTH);

        JTable table = new JTable(tableModel);
        ReportStyle.style(table);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(summary, BorderLayout.SOUTH);

        generateBtn.addActionListener(e -> generate());
    }

    private void generate() {
        try {
            LocalDate start = Ui.toDate(startSpinner);
            LocalDate end = Ui.toDate(endSpinner);
            if (end.isBefore(start)) {
                Ui.warn(this, "The end date cannot be earlier than the start date.");
                return;
            }

            List<Object[]> rows = controller.utilizationReport(start.toString(), end.toString());

            tableModel.setRowCount(0);
            int trips = 0, pax = 0, idle = 0;
            int topPax = 0;          // a transport must carry more than 0 passengers to be the top one
            String top = "-";
            for (Object[] row : rows) {
                int t = (Integer) row[4];
                int p = (Integer) row[5];
                trips += t;
                pax += p;
                if (t == 0) idle++;
                if (p > topPax) {
                    topPax = p;
                    top = "Transport " + row[0] + " (" + row[1] + ", " + row[2] + ") with " + p + " passengers";
                }
                tableModel.addRow(row);
            }

            summary.setText(
                "Report: Transport Utilization from " + start + " to " + end + "\n"
              + ReportStyle.stamp() + "\n"
              + "Transports listed: " + rows.size() + " | Completed bookings: " + trips
              + " | Total passengers: " + pax + " | Transports with no completed trips: " + idle + "\n"
              + "Most passengers carried: " + top + "\n"
              + "Definition: only Completed bookings within the date range are counted.");

            if (rows.isEmpty()) {
                JOptionPane.showMessageDialog(this, "No transport records found for that period.");
            }
        } catch (Exception ex) {
            Ui.error(this, ex);
        }
    }
}
