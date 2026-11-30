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
            new String[]{"Transport ID", "Type", "Driver", "Capacity", "Completed Bookings", "Total Passengers"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    private final JTextField startDateField = new JTextField(10);
    private final JTextField endDateField = new JTextField(10);

    public TransportReportPanel() {
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        LocalDate today = LocalDate.now();
        startDateField.setText(today.withDayOfMonth(1).toString());
        endDateField.setText(today.toString());

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.add(new JLabel("Start Date (yyyy-MM-dd):"));
        top.add(startDateField);
        top.add(new JLabel("End Date (yyyy-MM-dd):"));
        top.add(endDateField);
        JButton generateBtn = new JButton("Generate Report");
        top.add(generateBtn);
        add(top, BorderLayout.NORTH);

        add(new JScrollPane(new JTable(tableModel)), BorderLayout.CENTER);

        generateBtn.addActionListener(e -> generate());
    }

    private void generate() {
        try {
            List<Object[]> rows = controller.utilizationReport(startDateField.getText(), endDateField.getText());
            tableModel.setRowCount(0);
            for (Object[] row : rows) {
                tableModel.addRow(row);
            }
            if (rows.isEmpty()) {
                JOptionPane.showMessageDialog(this, "No transport records found for that period.");
            }
        } catch (Exception ex) {
            String message = (ex instanceof IllegalArgumentException)
                    ? ex.getMessage()
                    : "Database error: " + ex.getMessage();
            JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
