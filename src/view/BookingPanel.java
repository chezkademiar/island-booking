package view;

import controller.BookingController;
import model.Booking;

import javax.swing.*;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public class BookingPanel extends JPanel {
    private static final String NEW_TITLE = "New booking   (* = required)";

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
    private final JLabel resultLabel = Ui.hint(" ");

    private final JComboBox<String> routeBox = new JComboBox<>();
    private final JComboBox<Integer> transportBox = new JComboBox<>();
    private final JSpinner dateSpinner = Ui.dateSpinner();
    private final JSpinner timeSpinner = Ui.timeSpinner();
    private final Ui.HintField paxField = new Ui.HintField("e.g. 4", 6);
    private final JComboBox<String> statusBox =
            new JComboBox<>(new String[]{"Booked", "Completed", "Cancelled"});

    private final TitledBorder formBorder = BorderFactory.createTitledBorder(NEW_TITLE);
    private final JPanel form = new JPanel(new GridBagLayout());

    private int selectedId = -1;

    // a new booking cannot be in the past, so the form starts on tomorrow
    private static LocalDate defaultDate() {
        return LocalDate.now().plusDays(1);
    }

    public BookingPanel() {
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        routeBox.setPrototypeDisplayValue("MMMMMM");
        transportBox.setPrototypeDisplayValue(9999);
        Ui.setDate(dateSpinner, defaultDate());

        // top: find records
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.setBorder(BorderFactory.createTitledBorder("Find bookings"));
        JButton filterBtn = new JButton("Search");
        JButton showAllBtn = new JButton("Show All");
        top.add(new JLabel("Status:"));
        top.add(filterStatus);
        top.add(filterBtn);
        top.add(showAllBtn);
        top.add(Box.createHorizontalStrut(12));
        top.add(resultLabel);
        add(top, BorderLayout.NORTH);

        // center: results
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        ReportStyle.style(table);
        add(new JScrollPane(table), BorderLayout.CENTER);

        // bottom: form in two columns, then buttons
        form.setBorder(formBorder);
        Ui.addRow(form, 0, 0, "Route*", routeBox, "pick an existing route");
        Ui.addRow(form, 1, 0, "Transport ID*", transportBox, "pick an existing transport");
        Ui.addRow(form, 2, 0, "Travel date*", dateSpinner, "click year, month or day, then use the arrows");
        Ui.addRow(form, 3, 0, "Departure time*", timeSpinner, "24-hour, e.g. 13:30");
        Ui.addRow(form, 0, 1, "Pax*", paxField, "whole number, 1 or more");
        Ui.addRow(form, 1, 1, "Status*", statusBox, null);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton addBtn = new JButton("Add");
        JButton updateBtn = new JButton("Update Selected");
        JButton deleteBtn = new JButton("Delete Selected");
        JButton clearBtn = new JButton("Clear Form");
        buttons.add(addBtn);
        buttons.add(updateBtn);
        buttons.add(deleteBtn);
        buttons.add(clearBtn);

        JPanel south = new JPanel(new BorderLayout());
        south.add(form, BorderLayout.CENTER);
        south.add(buttons, BorderLayout.SOUTH);
        add(south, BorderLayout.SOUTH);

        // actions
        filterBtn.addActionListener(e -> loadTable());
        showAllBtn.addActionListener(e -> {
            filterStatus.setSelectedIndex(0);
            loadTable();
        });
        addBtn.addActionListener(e -> addBooking());
        updateBtn.addActionListener(e -> updateBooking());
        deleteBtn.addActionListener(e -> deleteBooking());
        clearBtn.addActionListener(e -> clearForm());
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                fillFormFromSelection();
            }
        });

        // refresh dropdowns and table every time this tab is opened
        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentShown(ComponentEvent e) {
                loadDropdowns();
                loadTable();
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
            Ui.error(this, ex);
        }
    }

    private void loadTable() {
        try {
            String status = (String) filterStatus.getSelectedItem();
            List<Booking> list = controller.list(status);
            tableModel.setRowCount(0);
            selectedId = -1;
            formBorder.setTitle(NEW_TITLE);   // the selection is gone, so the form is not editing anything
            form.repaint();
            for (Booking b : list) {
                tableModel.addRow(new Object[]{
                    b.getBookingId(), b.getRouteCode(), b.getTransportId(),
                    b.getTravelDate(), b.getDepartureTime(), b.getNumberOfPax(),
                    ReportStyle.peso(b.getTotalFare()), b.getStatus()});
            }
            resultLabel.setText("Showing " + list.size()
                    + (status.equals("All") ? "" : " " + status.toLowerCase()) + " booking(s)");
        } catch (Exception ex) {
            Ui.error(this, ex);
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
        Ui.setDate(dateSpinner, LocalDate.parse(tableModel.getValueAt(row, 3).toString()));
        Ui.setTime(timeSpinner, LocalTime.parse(tableModel.getValueAt(row, 4).toString()));
        paxField.setText(tableModel.getValueAt(row, 5).toString());
        statusBox.setSelectedItem(tableModel.getValueAt(row, 7));
        formBorder.setTitle("Editing booking #" + selectedId
                + "  -  change the fields, then click Update Selected");
        form.repaint();
    }

    private void addBooking() {
        try {
            controller.add((String) routeBox.getSelectedItem(), (Integer) transportBox.getSelectedItem(),
                    Ui.dateText(dateSpinner), Ui.timeText(timeSpinner), paxField.getText(),
                    (String) statusBox.getSelectedItem());
            Ui.info(this, "Booking added.");
            clearForm();
            filterStatus.setSelectedIndex(0);
            loadTable();
        } catch (Exception ex) {
            Ui.error(this, ex);
        }
    }

    private void updateBooking() {
        if (selectedId < 0) {
            Ui.warn(this, "Select a booking from the table first.");
            return;
        }
        try {
            controller.update(selectedId, (String) routeBox.getSelectedItem(),
                    (Integer) transportBox.getSelectedItem(),
                    Ui.dateText(dateSpinner), Ui.timeText(timeSpinner), paxField.getText(),
                    (String) statusBox.getSelectedItem());
            Ui.info(this, "Booking updated.");
            clearForm();
            filterStatus.setSelectedIndex(0);
            loadTable();
        } catch (Exception ex) {
            Ui.error(this, ex);
        }
    }

    private void deleteBooking() {
        if (selectedId < 0) {
            Ui.warn(this, "Select a booking from the table first.");
            return;
        }
        int choice = JOptionPane.showConfirmDialog(this,
                "Delete booking " + selectedId + "?", "Confirm delete", JOptionPane.YES_NO_OPTION);
        if (choice != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            controller.delete(selectedId);
            Ui.info(this, "Booking deleted.");
            clearForm();
            filterStatus.setSelectedIndex(0);
            loadTable();
        } catch (Exception ex) {
            Ui.error(this, ex);
        }
    }

    private void clearForm() {
        selectedId = -1;
        table.clearSelection();
        Ui.setDate(dateSpinner, defaultDate());
        Ui.setTime(timeSpinner, LocalTime.of(8, 0));
        paxField.setText("");
        if (routeBox.getItemCount() > 0) {
            routeBox.setSelectedIndex(0);
        }
        if (transportBox.getItemCount() > 0) {
            transportBox.setSelectedIndex(0);
        }
        statusBox.setSelectedIndex(0);
        formBorder.setTitle(NEW_TITLE);
        form.repaint();
    }
}
