package view;

import controller.BookingController;
import model.Booking;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class BookingPanel extends JPanel {
    private final BookingController controller = new BookingController();

    private final DefaultTableModel tableModel = new DefaultTableModel(
            new String[]{"ID", "Route", "Transport", "Date", "Time", "Pax", "Total Fare", "Status"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable table = new JTable(tableModel);

    private final JComboBox<String> filterStatus =
            new JComboBox<>(new String[]{"All", "Booked", "Completed", "Cancelled"});

    private final JComboBox<String> routeBox = new JComboBox<>();
    private final JComboBox<Integer> transportBox = new JComboBox<>();
    private final JTextField dateField = new JTextField(10);
    private final JTextField timeField = new JTextField(6);
    private final JTextField paxField = new JTextField(5);
    private final JComboBox<String> statusBox =
            new JComboBox<>(new String[]{"Booked", "Completed", "Cancelled"});

    private int selectedId = -1;

    public BookingPanel() {
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        // top: status filter
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.add(new JLabel("Filter by status:"));
        top.add(filterStatus);
        JButton filterBtn = new JButton("Apply Filter");
        top.add(filterBtn);
        add(top, BorderLayout.NORTH);

        // center: table
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        add(new JScrollPane(table), BorderLayout.CENTER);

        // bottom: form and buttons
        JPanel form = new JPanel(new FlowLayout(FlowLayout.LEFT));
        form.add(new JLabel("Route:"));
        form.add(routeBox);
        form.add(new JLabel("Transport ID:"));
        form.add(transportBox);
        form.add(new JLabel("Date (yyyy-MM-dd):"));
        form.add(dateField);
        form.add(new JLabel("Time (HH:mm):"));
        form.add(timeField);
        form.add(new JLabel("Pax:"));
        form.add(paxField);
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
        filterBtn.addActionListener(e -> loadTable());
        addBtn.addActionListener(e -> addBooking());
        updateBtn.addActionListener(e -> updateBooking());
        deleteBtn.addActionListener(e -> deleteBooking());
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
            routeBox.removeAllItems();
            for (String code : controller.routeCodes()) {
                routeBox.addItem(code);
            }
            transportBox.removeAllItems();
            for (Integer id : controller.transportIds()) {
                transportBox.addItem(id);
            }
        } catch (Exception ex) {
            showError(ex);
        }
    }

    private void loadTable() {
        try {
            List<Booking> list = controller.list((String) filterStatus.getSelectedItem());
            tableModel.setRowCount(0);
            selectedId = -1;
            for (Booking b : list) {
                tableModel.addRow(new Object[]{
                    b.getBookingId(), b.getRouteCode(), b.getTransportId(),
                    b.getTravelDate(), b.getDepartureTime(), b.getNumberOfPax(),
                    b.getTotalFare(), b.getStatus()});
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
        routeBox.setSelectedItem(tableModel.getValueAt(row, 1));
        transportBox.setSelectedItem(tableModel.getValueAt(row, 2));
        dateField.setText(tableModel.getValueAt(row, 3).toString());
        timeField.setText(tableModel.getValueAt(row, 4).toString());
        paxField.setText(tableModel.getValueAt(row, 5).toString());
        statusBox.setSelectedItem(tableModel.getValueAt(row, 7));
    }

    private void addBooking() {
        try {
            controller.add((String) routeBox.getSelectedItem(), (Integer) transportBox.getSelectedItem(),
                    dateField.getText(), timeField.getText(), paxField.getText(),
                    (String) statusBox.getSelectedItem());
            JOptionPane.showMessageDialog(this, "Booking added.");
            clearForm();
            loadTable();
        } catch (Exception ex) {
            showError(ex);
        }
    }

    private void updateBooking() {
        if (selectedId < 0) {
            JOptionPane.showMessageDialog(this, "Select a booking from the table first.");
            return;
        }
        try {
            controller.update(selectedId, (String) routeBox.getSelectedItem(),
                    (Integer) transportBox.getSelectedItem(),
                    dateField.getText(), timeField.getText(), paxField.getText(),
                    (String) statusBox.getSelectedItem());
            JOptionPane.showMessageDialog(this, "Booking updated.");
            clearForm();
            loadTable();
        } catch (Exception ex) {
            showError(ex);
        }
    }

    private void deleteBooking() {
        if (selectedId < 0) {
            JOptionPane.showMessageDialog(this, "Select a booking from the table first.");
            return;
        }
        int choice = JOptionPane.showConfirmDialog(this,
                "Delete booking " + selectedId + "?", "Confirm delete", JOptionPane.YES_NO_OPTION);
        if (choice != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            controller.delete(selectedId);
            JOptionPane.showMessageDialog(this, "Booking deleted.");
            clearForm();
            loadTable();
        } catch (Exception ex) {
            showError(ex);
        }
    }

    private void clearForm() {
        selectedId = -1;
        table.clearSelection();
        dateField.setText("");
        timeField.setText("");
        paxField.setText("");
        if (routeBox.getItemCount() > 0) {
            routeBox.setSelectedIndex(0);
        }
        if (transportBox.getItemCount() > 0) {
            transportBox.setSelectedIndex(0);
        }
        statusBox.setSelectedIndex(0);
    }

    private void showError(Exception ex) {
        String message = (ex instanceof IllegalArgumentException)
                ? ex.getMessage()
                : "Database error: " + ex.getMessage();
        JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
    }
}