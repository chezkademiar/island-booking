package view;

import controller.RouteController;
import model.Route;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class RoutePanel extends JPanel {
    private final RouteController controller = new RouteController();

    private final DefaultTableModel tableModel = new DefaultTableModel(
            new String[]{"Route Code", "Origin", "Destination", "Transport Type",
                         "Duration (min)", "Base Fare", "Status"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable table = new JTable(tableModel);

    private final JComboBox<String> originBox = new JComboBox<>();
    private final JComboBox<String> destinationBox = new JComboBox<>();
    private final JComboBox<String> typeBox =
            new JComboBox<>(new String[]{"Boat", "Speedboat", "Ferry"});
    private final JTextField durationField = new JTextField(5);
    private final JTextField fareField = new JTextField(8);
    private final JComboBox<String> statusBox =
            new JComboBox<>(new String[]{"Active", "Inactive"});

    private String selectedCode = null;

    public RoutePanel() {
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        // top: explains what the table shows
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.add(new JLabel("Routes between Open destinations (origin and destination both Open)"));
        add(top, BorderLayout.NORTH);

        // center: table
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        add(new JScrollPane(table), BorderLayout.CENTER);

        // bottom: form and buttons
        JPanel form = new JPanel(new FlowLayout(FlowLayout.LEFT));
        form.add(new JLabel("Origin:"));
        form.add(originBox);
        form.add(new JLabel("Destination:"));
        form.add(destinationBox);
        form.add(new JLabel("Transport type:"));
        form.add(typeBox);
        form.add(new JLabel("Travel duration (minutes):"));
        form.add(durationField);
        form.add(new JLabel("Base fare:"));
        form.add(fareField);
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

        // actions
        addBtn.addActionListener(e -> addRoute());
        updateBtn.addActionListener(e -> updateRoute());
        deleteBtn.addActionListener(e -> deleteRoute());
        clearBtn.addActionListener(e -> clearForm());
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                fillFormFromSelection();
            }
        });

        loadDropdowns();
        loadTable();
    }

    private void loadDropdowns() {
        try {
            originBox.removeAllItems();
            destinationBox.removeAllItems();
            for (String code : controller.openDestinationCodes()) {
                originBox.addItem(code);
                destinationBox.addItem(code);
            }
        } catch (Exception ex) {
            showError(ex);
        }
    }

    private void loadTable() {
        try {
            List<Route> list = controller.list();
            tableModel.setRowCount(0);
            selectedCode = null;
            for (Route r : list) {
                tableModel.addRow(new Object[]{
                    r.getRouteCode(), r.getOriginCode(), r.getDestinationCode(),
                    r.getTransportType(), r.getTravelDuration(), r.getBaseFare(), r.getStatus()});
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
        selectedCode = (String) tableModel.getValueAt(row, 0);
        originBox.setSelectedItem(tableModel.getValueAt(row, 1));
        destinationBox.setSelectedItem(tableModel.getValueAt(row, 2));
        typeBox.setSelectedItem(tableModel.getValueAt(row, 3));
        durationField.setText(tableModel.getValueAt(row, 4).toString());
        fareField.setText(tableModel.getValueAt(row, 5).toString());
        statusBox.setSelectedItem(tableModel.getValueAt(row, 6));
    }

    private void addRoute() {
        try {
            controller.add((String) originBox.getSelectedItem(), (String) destinationBox.getSelectedItem(),
                    (String) typeBox.getSelectedItem(), durationField.getText(), fareField.getText(),
                    (String) statusBox.getSelectedItem());
            JOptionPane.showMessageDialog(this, "Route added.");
            clearForm();
            loadTable();
        } catch (Exception ex) {
            showError(ex);
        }
    }

    private void updateRoute() {
        if (selectedCode == null) {
            JOptionPane.showMessageDialog(this, "Select a route from the table first.");
            return;
        }
        try {
            controller.update(selectedCode, (String) originBox.getSelectedItem(),
                    (String) destinationBox.getSelectedItem(), (String) typeBox.getSelectedItem(),
                    durationField.getText(), fareField.getText(), (String) statusBox.getSelectedItem());
            JOptionPane.showMessageDialog(this, "Route updated.");
            clearForm();
            loadTable();
        } catch (Exception ex) {
            showError(ex);
        }
    }

    private void deleteRoute() {
        if (selectedCode == null) {
            JOptionPane.showMessageDialog(this, "Select a route from the table first.");
            return;
        }
        int choice = JOptionPane.showConfirmDialog(this,
                "Delete route " + selectedCode + "?", "Confirm delete", JOptionPane.YES_NO_OPTION);
        if (choice != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            controller.delete(selectedCode);
            JOptionPane.showMessageDialog(this, "Route deleted.");
            clearForm();
            loadTable();
        } catch (Exception ex) {
            showError(ex);
        }
    }

    private void clearForm() {
        selectedCode = null;
        table.clearSelection();
        durationField.setText("");
        fareField.setText("");
        if (originBox.getItemCount() > 0) {
            originBox.setSelectedIndex(0);
        }
        if (destinationBox.getItemCount() > 0) {
            destinationBox.setSelectedIndex(0);
        }
        typeBox.setSelectedIndex(0);
        statusBox.setSelectedIndex(0);
    }

    private void showError(Exception ex) {
        String message = (ex instanceof IllegalArgumentException)
                ? ex.getMessage()
                : "Database error: " + ex.getMessage();
        JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
    }
}
