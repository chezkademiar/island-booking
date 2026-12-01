package view;

import controller.TransportController;
import model.Transport;

import javax.swing.*;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class TransportPanel extends JPanel {
    // true = show all records when the tab opens; false = empty until the user clicks Search
    private static final boolean SHOW_ALL_ON_OPEN = true;
    private static final String NEW_TITLE = "New transport   (* = required)";

    private final TransportController controller = new TransportController();
    private List<Transport> shown = new ArrayList<>();

    private final DefaultTableModel tableModel = new DefaultTableModel(
            new String[]{"ID", "Type", "Capacity", "Driver Name", "Status"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable table = new JTable(tableModel);

    private final JComboBox<String> filterBox =
            new JComboBox<>(new String[]{"All", "Available", "Maintenance", "In-Transit"});
    private final JLabel resultLabel = Ui.hint(" ");

    private final JComboBox<String> typeBox = new JComboBox<>(new String[]{"Boat", "Speedboat", "Ferry"});
    private final Ui.HintField capacityField = new Ui.HintField("e.g. 20", 6);
    private final Ui.HintField driverField = new Ui.HintField("e.g. Juan Dela Cruz", 20);
    private final JComboBox<String> statusBox =
            new JComboBox<>(new String[]{"Available", "Maintenance", "In-Transit"});

    private final TitledBorder formBorder = BorderFactory.createTitledBorder(NEW_TITLE);
    private final JPanel form = new JPanel(new GridBagLayout());

    private int selectedId = -1;

    public TransportPanel() {
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        // top: find records
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.setBorder(BorderFactory.createTitledBorder("Find transport"));
        JButton searchBtn = new JButton("Search");
        JButton showAllBtn = new JButton("Show All");
        top.add(new JLabel("Status:"));
        top.add(filterBox);
        top.add(searchBtn);
        top.add(showAllBtn);
        top.add(Box.createHorizontalStrut(12));
        top.add(resultLabel);
        add(top, BorderLayout.NORTH);

        // center: results
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        ReportStyle.style(table);
        add(new JScrollPane(table), BorderLayout.CENTER);

        // bottom: form and buttons
        form.setBorder(formBorder);
        Ui.addRow(form, 0, 0, "Type*", typeBox, null);
        Ui.addRow(form, 1, 0, "Capacity*", capacityField, "number of passengers it can carry");
        Ui.addRow(form, 2, 0, "Driver name*", driverField, null);
        Ui.addRow(form, 3, 0, "Status*", statusBox, null);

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
        searchBtn.addActionListener(e -> loadTable());
        showAllBtn.addActionListener(e -> {
            filterBox.setSelectedIndex(0);
            loadTable();
        });
        addBtn.addActionListener(e -> addTransport());
        updateBtn.addActionListener(e -> updateTransport());
        deleteBtn.addActionListener(e -> deleteTransport());
        clearBtn.addActionListener(e -> clearForm());
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                fillFormFromSelection();
            }
        });

        if (SHOW_ALL_ON_OPEN) {
            loadTable();
        } else {
            resultLabel.setText("Choose a status and click Search to see records.");
        }
    }

    private void loadTable() {
        try {
            String status = (String) filterBox.getSelectedItem();
            shown = controller.list(status);
            tableModel.setRowCount(0);
            for (Transport t : shown) {
                tableModel.addRow(new Object[]{
                    t.getTransportId(), t.getTransportType(), t.getCapacity(),
                    t.getDriverName(), t.getStatus()});
            }
            resultLabel.setText("Showing " + shown.size()
                    + (status.equals("All") ? "" : " " + status.toLowerCase()) + " transport unit(s)");

            // reloading removes the highlighted row, so forget the old selection too
            selectedId = -1;
            formBorder.setTitle(NEW_TITLE);
            form.repaint();
        } catch (Exception ex) {
            showProblem(ex);
        }
    }

    private void fillFormFromSelection() {
        int row = table.getSelectedRow();
        if (row < 0 || row >= shown.size()) {
            return;
        }
        Transport t = shown.get(row);
        selectedId = t.getTransportId();
        typeBox.setSelectedItem(t.getTransportType());
        capacityField.setText(String.valueOf(t.getCapacity()));
        driverField.setText(t.getDriverName());
        statusBox.setSelectedItem(t.getStatus());
        formBorder.setTitle("Editing transport #" + selectedId
                + "  -  change the fields, then click Update Selected");
        form.repaint();
    }

    // returns an error message, or null when the input is fine
    private String checkInput() {
        String capacity = capacityField.getText().trim();
        String driver = driverField.getText().trim();

        if (capacity.isEmpty() || driver.isEmpty()) {
            return "Please fill in all fields marked with *.";
        }
        if (driver.length() > 100) {
            return "Driver name must be 100 characters or fewer.";
        }
        return null;   // the controller checks that capacity is a whole number of at least 1
    }

    private void addTransport() {
        String error = checkInput();
        if (error != null) {
            Ui.warn(this, error);
            return;
        }
        try {
            controller.add((String) typeBox.getSelectedItem(), capacityField.getText(),
                    driverField.getText(), (String) statusBox.getSelectedItem());
            Ui.info(this, "Transport added.");
            clearForm();
            filterBox.setSelectedIndex(0);
            loadTable();
        } catch (Exception ex) {
            showProblem(ex);
        }
    }

    private void updateTransport() {
        if (selectedId < 0) {
            Ui.warn(this, "Select a transport from the table first.");
            return;
        }
        String error = checkInput();
        if (error != null) {
            Ui.warn(this, error);
            return;
        }
        try {
            controller.update(selectedId, (String) typeBox.getSelectedItem(), capacityField.getText(),
                    driverField.getText(), (String) statusBox.getSelectedItem());
            Ui.info(this, "Transport updated.");
            clearForm();
            filterBox.setSelectedIndex(0);
            loadTable();
        } catch (Exception ex) {
            showProblem(ex);
        }
    }

    private void deleteTransport() {
        if (selectedId < 0) {
            Ui.warn(this, "Select a transport from the table first.");
            return;
        }
        int choice = JOptionPane.showConfirmDialog(this,
                "Delete transport " + selectedId + "?", "Confirm delete", JOptionPane.YES_NO_OPTION);
        if (choice != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            controller.delete(selectedId);
            Ui.info(this, "Transport deleted.");
            clearForm();
            filterBox.setSelectedIndex(0);
            loadTable();
        } catch (Exception ex) {
            showProblem(ex);   // e.g. "Cannot delete transport because it is referenced by existing bookings."
        }
    }

    private void clearForm() {
        selectedId = -1;
        table.clearSelection();
        typeBox.setSelectedIndex(0);
        capacityField.setText("");
        driverField.setText("");
        statusBox.setSelectedIndex(0);
        formBorder.setTitle(NEW_TITLE);
        form.repaint();
    }

    // rule messages (IllegalArgumentException) are warnings; anything else is a real error
    private void showProblem(Exception ex) {
        if (ex instanceof IllegalArgumentException) {
            Ui.warn(this, ex.getMessage());
        } else {
            Ui.error(this, ex);
        }
    }
}
