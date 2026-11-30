package view;

import controller.TransportController;
import model.Transport;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class TransportPanel extends JPanel {
    private final TransportController controller = new TransportController();

    private final DefaultTableModel tableModel = new DefaultTableModel(
            new String[]{"ID", "Type", "Capacity", "Driver Name", "Status"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable table = new JTable(tableModel);

    private final JComboBox<String> filterStatus =
            new JComboBox<>(new String[]{"All", "Available", "Maintenance", "In-Transit"});

    private final JTextField typeField = new JTextField(12);
    private final JTextField capacityField = new JTextField(6);
    private final JTextField driverField = new JTextField(16);
    private final JComboBox<String> statusBox =
            new JComboBox<>(new String[]{"Available", "Maintenance", "In-Transit"});

    private int selectedId = -1;

    public TransportPanel() {
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.add(new JLabel("Filter by status:"));
        top.add(filterStatus);
        JButton filterBtn = new JButton("Apply Filter");
        top.add(filterBtn);
        add(top, BorderLayout.NORTH);

        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel form = new JPanel(new FlowLayout(FlowLayout.LEFT));
        form.add(new JLabel("Type:"));
        form.add(typeField);
        form.add(new JLabel("Capacity:"));
        form.add(capacityField);
        form.add(new JLabel("Driver:"));
        form.add(driverField);
        form.add(new JLabel("Status:"));
        form.add(statusBox);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton addBtn = new JButton("Add");
        JButton updateBtn = new JButton("Update");
        JButton deleteBtn = new JButton("Delete");
        JButton clearBtn = new JButton("Clear");
        buttons.add(addBtn);
        buttons.add(updateBtn);
        buttons.add(deleteBtn);
        buttons.add(clearBtn);

        JPanel south = new JPanel(new GridLayout(2, 1));
        south.add(form);
        south.add(buttons);
        add(south, BorderLayout.SOUTH);

        filterBtn.addActionListener(e -> loadTable());
        addBtn.addActionListener(e -> addTransport());
        updateBtn.addActionListener(e -> updateTransport());
        deleteBtn.addActionListener(e -> deleteTransport());
        clearBtn.addActionListener(e -> clearForm());
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                fillFormFromSelection();
            }
        });

        loadTable();
    }

    private void loadTable() {
        try {
            List<Transport> list = controller.list((String) filterStatus.getSelectedItem());
            tableModel.setRowCount(0);
            selectedId = -1;
            for (Transport t : list) {
                tableModel.addRow(new Object[]{
                    t.getTransportId(), t.getTransportType(), t.getCapacity(),
                    t.getDriverName(), t.getStatus()
                });
            }
        } catch (Exception ex) {
            showError(ex);
        }
    }

    private void fillFormFromSelection() {
        int row = table.getSelectedRow();
        if (row < 0) {
            return;
        }
        selectedId = (int) tableModel.getValueAt(row, 0);
        typeField.setText(tableModel.getValueAt(row, 1).toString());
        capacityField.setText(tableModel.getValueAt(row, 2).toString());
        driverField.setText(tableModel.getValueAt(row, 3).toString());
        statusBox.setSelectedItem(tableModel.getValueAt(row, 4));
    }

    private void addTransport() {
        try {
            controller.add(typeField.getText(), capacityField.getText(),
                    driverField.getText(), (String) statusBox.getSelectedItem());
            JOptionPane.showMessageDialog(this, "Transport added.");
            clearForm();
            loadTable();
        } catch (Exception ex) {
            showError(ex);
        }
    }

    private void updateTransport() {
        if (selectedId < 0) {
            JOptionPane.showMessageDialog(this, "Select a transport record from the table first.");
            return;
        }
        try {
            controller.update(selectedId, typeField.getText(), capacityField.getText(),
                    driverField.getText(), (String) statusBox.getSelectedItem());
            JOptionPane.showMessageDialog(this, "Transport updated.");
            clearForm();
            loadTable();
        } catch (Exception ex) {
            showError(ex);
        }
    }

    private void deleteTransport() {
        if (selectedId < 0) {
            JOptionPane.showMessageDialog(this, "Select a transport record from the table first.");
            return;
        }
        int choice = JOptionPane.showConfirmDialog(this,
                "Delete transport " + selectedId + "?", "Confirm delete", JOptionPane.YES_NO_OPTION);
        if (choice != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            controller.delete(selectedId);
            JOptionPane.showMessageDialog(this, "Transport deleted.");
            clearForm();
            loadTable();
        } catch (Exception ex) {
            showError(ex);
        }
    }

    private void clearForm() {
        selectedId = -1;
        table.clearSelection();
        typeField.setText("");
        capacityField.setText("");
        driverField.setText("");
        statusBox.setSelectedIndex(0);
    }

    private void showError(Exception ex) {
        String message = (ex instanceof IllegalArgumentException)
                ? ex.getMessage()
                : "Database error: " + ex.getMessage();
        JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
    }
}
