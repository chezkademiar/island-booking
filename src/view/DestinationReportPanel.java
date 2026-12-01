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
    private final JLabel titleLabel = new JLabel(" ");
    private final DefaultTableModel tableModel = new DefaultTableModel(
            new String[]{"Island Destination", "Total Tourists"}, 0) {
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

        JPanel north = new JPanel(new BorderLayout());
        north.add(top, BorderLayout.NORTH);
        north.add(titleLabel, BorderLayout.SOUTH);

        add(north, BorderLayout.NORTH);
        add(new JScrollPane(new JTable(tableModel)), BorderLayout.CENTER);
    }

    private void generate() {
        try {
            int month = monthBox.getSelectedIndex() + 1;
            int year = (Integer) yearBox.getSelectedItem();
            List<Object[]> rows = dao.touristReport(month, year);

            tableModel.setRowCount(0);
            for (Object[] row : rows) tableModel.addRow(row);

            titleLabel.setText("Total tourists per island destination for "
                    + monthBox.getSelectedItem() + " " + year);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}

