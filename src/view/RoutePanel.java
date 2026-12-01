package view;

import controller.RouteController;
import model.Route;

import javax.swing.*;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.HierarchyEvent;
import java.util.ArrayList;
import java.util.List;

public class RoutePanel extends JPanel {
    private static final String NEW_TITLE = "New route   (* = required, route code is assigned automatically)";
    private static final String CODE_SAMPLE = "XXXXXXXX";

    private final RouteController controller = new RouteController();
    private List<Route> shown = new ArrayList<>();

    private final DefaultTableModel tableModel = new DefaultTableModel(
            new String[]{"Route Code", "Origin", "Destination", "Transport Type",
                         "Duration (min)", "Base Fare", "Status"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable table = new JTable(tableModel);

    private final JComboBox<String> filterBox = new JComboBox<>(new String[]{"All", "Active", "Inactive"});
    private final JLabel resultLabel = Ui.hint(" ");

    private final JComboBox<String> originBox = new JComboBox<>();
    private final JComboBox<String> destinationBox = new JComboBox<>();
    private final JComboBox<String> typeBox = new JComboBox<>(new String[]{"Boat", "Speedboat", "Ferry"});
    private final Ui.HintField durationField = new Ui.HintField("e.g. 120", 6);
    private final Ui.HintField fareField = new Ui.HintField("e.g. 1500.00", 10);
    private final JComboBox<String> statusBox = new JComboBox<>(new String[]{"Active", "Inactive"});

    private final TitledBorder formBorder = BorderFactory.createTitledBorder(NEW_TITLE);
    private final JPanel form = new JPanel(new GridBagLayout());

    private String selectedCode = null;

    public RoutePanel() {
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        originBox.setPrototypeDisplayValue(CODE_SAMPLE);
        destinationBox.setPrototypeDisplayValue(CODE_SAMPLE);

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.setBorder(BorderFactory.createTitledBorder("Find routes (between Open destinations)"));
        JButton searchBtn = new JButton("Search");
        JButton showAllBtn = new JButton("Show All");
        top.add(new JLabel("Status:"));
        top.add(filterBox);
        top.add(searchBtn);
        top.add(showAllBtn);
        top.add(Box.createHorizontalStrut(12));
        top.add(resultLabel);
        add(top, BorderLayout.NORTH);

        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        ReportStyle.style(table);
        add(new JScrollPane(table), BorderLayout.CENTER);

        form.setBorder(formBorder);
        Ui.addRow(form, 0, 0, "Origin*", originBox, "Open islands only");
        Ui.addRow(form, 1, 0, "Destination*", destinationBox, "Open islands only, must be different from the origin");
        Ui.addRow(form, 2, 0, "Transport type*", typeBox, null);
        Ui.addRow(form, 3, 0, "Travel duration*", durationField, "in minutes");
        Ui.addRow(form, 4, 0, "Base fare*", fareField, "in pesos per passenger, must be more than 0");
        Ui.addRow(form, 5, 0, "Status*", statusBox, null);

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

        searchBtn.addActionListener(e -> loadTable());
        showAllBtn.addActionListener(e -> {
            filterBox.setSelectedIndex(0);
            loadTable();
        });
        addBtn.addActionListener(e -> addRoute());
        updateBtn.addActionListener(e -> updateRoute());
        deleteBtn.addActionListener(e -> deleteRoute());
        clearBtn.addActionListener(e -> clearForm());
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                fillFormFromSelection();
            }
        });

        addHierarchyListener(e -> {
            if ((e.getChangeFlags() & HierarchyEvent.SHOWING_CHANGED) != 0 && isShowing()) {
                loadDropdowns();
                filterBox.setSelectedIndex(0);
                loadTable();
                clearForm();
            }
        });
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
            Ui.error(this, ex);
        }
    }

    private void loadTable() {
        try {
            String status = (String) filterBox.getSelectedItem();
            shown = controller.list(status);
            tableModel.setRowCount(0);
            for (Route r : shown) {
                tableModel.addRow(new Object[]{
                    r.getRouteCode(), r.getOriginCode(), r.getDestinationCode(),
                    r.getTransportType(), r.getTravelDuration(),
                    ReportStyle.peso(r.getBaseFare()), r.getStatus()});
            }
            resultLabel.setText("Showing " + shown.size()
                    + (status.equals("All") ? "" : " " + status.toLowerCase()) + " route(s)");
        } catch (Exception ex) {
            Ui.error(this, ex);
        }
    }

    private void fillFormFromSelection() {
        int row = table.getSelectedRow();
        if (row < 0 || row >= shown.size()) {
            return;
        }
        Route r = shown.get(row);
        selectedCode = r.getRouteCode();
        originBox.setSelectedItem(r.getOriginCode());
        destinationBox.setSelectedItem(r.getDestinationCode());
        typeBox.setSelectedItem(r.getTransportType());
        durationField.setText(String.valueOf(r.getTravelDuration()));
        fareField.setText(String.format("%.2f", r.getBaseFare()));
        statusBox.setSelectedItem(r.getStatus());
        formBorder.setTitle("Editing route " + selectedCode
                + "  -  change the fields, then click Update Selected");
        form.repaint();
    }

    private void addRoute() {
        try {
            String code = controller.add((String) originBox.getSelectedItem(),
                    (String) destinationBox.getSelectedItem(), (String) typeBox.getSelectedItem(),
                    durationField.getText(), fareField.getText(), (String) statusBox.getSelectedItem());
            Ui.info(this, "Route " + code + " added.");
            clearForm();
            filterBox.setSelectedIndex(0);
            loadTable();
        } catch (Exception ex) {
            Ui.error(this, ex);
        }
    }

    private void updateRoute() {
        if (selectedCode == null) {
            Ui.warn(this, "Select a route from the table first.");
            return;
        }
        try {
            controller.update(selectedCode, (String) originBox.getSelectedItem(),
                    (String) destinationBox.getSelectedItem(), (String) typeBox.getSelectedItem(),
                    durationField.getText(), fareField.getText(), (String) statusBox.getSelectedItem());
            Ui.info(this, "Route updated.");
            clearForm();
            filterBox.setSelectedIndex(0);
            loadTable();
        } catch (Exception ex) {
            Ui.error(this, ex);
        }
    }

    private void deleteRoute() {
        if (selectedCode == null) {
            Ui.warn(this, "Select a route from the table first.");
            return;
        }
        int choice = JOptionPane.showConfirmDialog(this,
                "Delete route " + selectedCode + "?", "Confirm delete", JOptionPane.YES_NO_OPTION);
        if (choice != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            controller.delete(selectedCode);
            Ui.info(this, "Route deleted.");
            clearForm();
            filterBox.setSelectedIndex(0);
            loadTable();
        } catch (Exception ex) {
            Ui.error(this, ex);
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
        formBorder.setTitle(NEW_TITLE);
        form.repaint();
    }
}
