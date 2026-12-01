package view;

import model.DestinationDAO;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.List;

/** Island Destination record management screen (Jacqui). Written in code, no designer. */
public class DestinationPanel extends JPanel {

    private interface Action { void run() throws Exception; }

    private final DestinationDAO dao = new DestinationDAO();

    private final JTextField codeField = new JTextField(12);
    private final JTextField nameField = new JTextField(20);
    private final JTextField locationField = new JTextField(20);
    private final JTextField feeField = new JTextField(12);
    private final JComboBox<String> statusBox = new JComboBox<>(new String[]{"Open", "Closed"});
    private final JComboBox<String> filterBox = new JComboBox<>(new String[]{"All", "Open", "Closed"});

    private final DefaultTableModel tableModel = new DefaultTableModel(
            new String[]{"Island Code", "Name", "Location", "Entrance Fee", "Status"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable table = new JTable(tableModel);

    public DestinationPanel() {
        setLayout(new BorderLayout(10, 10));
        setBorder(new EmptyBorder(10, 10, 10, 10));
        add(buildForm(), BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(buildFilterBar(), BorderLayout.SOUTH);

        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) fillFormFromSelection();   // view a record
        });
        attempt(this::applyFilter);
    }

    // ---------- layout ----------
    private JPanel buildForm() {
        JPanel fields = new JPanel(new GridLayout(5, 2, 5, 5));
        fields.add(new JLabel("Island Code:"));        fields.add(codeField);
        fields.add(new JLabel("Destination Name:"));   fields.add(nameField);
        fields.add(new JLabel("Location:"));           fields.add(locationField);
        fields.add(new JLabel("Entrance Fee:"));       fields.add(feeField);
        fields.add(new JLabel("Status:"));             fields.add(statusBox);

        JButton addBtn = new JButton("Add");
        JButton updateBtn = new JButton("Update");
        JButton deleteBtn = new JButton("Delete");
        JButton clearBtn = new JButton("Clear");
        addBtn.addActionListener(e -> onAdd());
        updateBtn.addActionListener(e -> onUpdate());
        deleteBtn.addActionListener(e -> onDelete());
        clearBtn.addActionListener(e -> clearForm());

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT));
        buttons.add(addBtn); buttons.add(updateBtn); buttons.add(deleteBtn); buttons.add(clearBtn);

        JPanel form = new JPanel(new BorderLayout(5, 5));
        form.add(fields, BorderLayout.CENTER);
        form.add(buttons, BorderLayout.SOUTH);
        return form;
    }

    private JPanel buildFilterBar() {
        JButton filterBtn = new JButton("Filter by Status");
        JButton viewAllBtn = new JButton("View All");
        filterBtn.addActionListener(e -> attempt(this::applyFilter));
        viewAllBtn.addActionListener(e -> attempt(this::viewAll));

        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        bar.add(new JLabel("Status:"));
        bar.add(filterBox);
        bar.add(filterBtn);
        bar.add(viewAllBtn);
        return bar;
    }

    // ---------- actions ----------
    private void onAdd() {
        attempt(() -> {
            String code = codeField.getText().trim();
            String name = nameField.getText().trim();
            String location = locationField.getText().trim();
            double fee = parseFee();
            validate(code, name, location);
            if (dao.exists(code)) throw new Exception("That island code already exists.");
            dao.add(code, name, location, fee, (String) statusBox.getSelectedItem());
            JOptionPane.showMessageDialog(this, "Destination added.");
            clearForm();
            applyFilter();
        });
    }

    private void onUpdate() {
        attempt(() -> {
            String code = codeField.getText().trim();
            String name = nameField.getText().trim();
            String location = locationField.getText().trim();
            double fee = parseFee();
            validate(code, name, location);
            if (!dao.update(code, name, location, fee, (String) statusBox.getSelectedItem()))
                throw new Exception("No destination found with that island code.");
            JOptionPane.showMessageDialog(this, "Destination updated.");
            clearForm();
            applyFilter();
        });
    }

    private void onDelete() {
        attempt(() -> {
            String code = codeField.getText().trim();
            if (code.isEmpty()) throw new Exception("Select a destination first.");
            int ok = JOptionPane.showConfirmDialog(this, "Delete destination " + code + "?",
                    "Confirm delete", JOptionPane.YES_NO_OPTION);
            if (ok != JOptionPane.YES_OPTION) return;
            try {
                if (!dao.delete(code)) throw new Exception("No destination found with that island code.");
            } catch (SQLIntegrityConstraintViolationException e) {
                throw new Exception("Cannot delete: this destination is used by existing routes.");
            }
            clearForm();
            applyFilter();
        });
    }

    private void viewAll() throws Exception {
        filterBox.setSelectedItem("All");
        loadTable(dao.findAll());
    }

    private void applyFilter() throws Exception {
        String status = (String) filterBox.getSelectedItem();
        loadTable("All".equals(status) ? dao.findAll() : dao.findByStatus(status));
    }

    // ---------- helpers ----------
    private void validate(String code, String name, String location) throws Exception {
        if (code.isEmpty() || code.length() > 10)
            throw new Exception("Island code is required (max 10 characters).");
        if (name.isEmpty()) throw new Exception("Destination name is required.");
        if (location.isEmpty()) throw new Exception("Location is required.");
    }

    private double parseFee() throws Exception {
        double fee;
        try {
            fee = Double.parseDouble(feeField.getText().trim());
        } catch (NumberFormatException e) {
            throw new Exception("Entrance fee must be a number.");
        }
        if (fee < 0) throw new Exception("Entrance fee cannot be negative.");
        return fee;
    }

    private void loadTable(List<Object[]> rows) {
        tableModel.setRowCount(0);
        for (Object[] row : rows) tableModel.addRow(row);
    }

    private void fillFormFromSelection() {
        int row = table.getSelectedRow();
        if (row < 0) return;
        codeField.setText(String.valueOf(tableModel.getValueAt(row, 0)));
        nameField.setText(String.valueOf(tableModel.getValueAt(row, 1)));
        locationField.setText(String.valueOf(tableModel.getValueAt(row, 2)));
        feeField.setText(String.valueOf(tableModel.getValueAt(row, 3)));
        statusBox.setSelectedItem(String.valueOf(tableModel.getValueAt(row, 4)));
        codeField.setEditable(false);   // the code is the key, so it can't change on update
    }

    private void clearForm() {
        codeField.setText("");
        nameField.setText("");
        locationField.setText("");
        feeField.setText("");
        statusBox.setSelectedIndex(0);
        codeField.setEditable(true);
        table.clearSelection();
    }

    private void attempt(Action action) {
        try {
            action.run();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
