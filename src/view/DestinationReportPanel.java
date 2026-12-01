package view;

import model.DestinationDAO;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.util.List;

/** Island Destination Report (Jacqui): total tourists per destination for a month and year. */
public class DestinationReportPanel extends JPanel {

    private static final String[] MONTHS = {"January", "February", "March", "April", "May", "June",
            "July", "August", "September", "October", "November", "December"};

    private final DestinationDAO dao = new DestinationDAO();
    private final JComboBox<String> monthBox = new JComboBox<>(MONTHS);
    private final JComboBox<Integer> yearBox = new JComboBox<>();
    private final JTextArea summary = ReportStyle.summaryBox();
    private final DefaultTableModel tableModel = new DefaultTableModel(
            new String[]{"Island Destination", "Total Tourists", "Booking IDs"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };

    public DestinationReportPanel() {
        setLayout(new BorderLayout(10, 10));
        setBorder(new EmptyBorder(10, 10, 10, 10));

        for (int y = 2024; y <= 2030; y++) yearBox.addItem(y);
        LocalDate today = LocalDate.now();
        monthBox.setSelectedIndex(today.getMonthValue() - 1);
        if (today.getYear() >= 2024 && today.getYear() <= 2030) yearBox.setSelectedItem(today.getYear());

        JButton generateBtn = new JButton("Generate Report");
        generateBtn.addActionListener(e -> generate());

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.add(new JLabel("Month:")); top.add(monthBox);
        top.add(new JLabel("Year:"));  top.add(yearBox);
        top.add(generateBtn);

        JTable table = new JTable(tableModel);
        ReportStyle.style(table);

        add(top, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(summary, BorderLayout.SOUTH);
    }

    private void generate() {
        try {
            int month = monthBox.getSelectedIndex() + 1;
            int year = (Integer) yearBox.getSelectedItem();
            List<Object[]> rows = dao.touristReport(month, year);

            tableModel.setRowCount(0);
            int totalTourists = 0, withTourists = 0;
            for (Object[] row : rows) {
                int n = (Integer) row[1];
                totalTourists += n;
                if (n > 0) withTourists++;
                tableModel.addRow(row);
            }
            String top = (totalTourists > 0)
                    ? rows.get(0)[0] + " (" + rows.get(0)[1] + " tourists)" : "-";

            summary.setText(
                "Report: Total tourists per island destination for " + monthBox.getSelectedItem() + " " + year + "\n"
              + ReportStyle.stamp() + "\n"
              + "Destinations listed: " + rows.size() + " | With tourists: " + withTourists
              + " | Total tourists: " + totalTourists + "\n"
              + "Top destination: " + top + "\n"
              + "Definition: tourists = total passengers on Completed bookings whose route ends at the destination.");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
