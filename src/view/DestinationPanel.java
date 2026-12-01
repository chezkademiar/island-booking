package view;

import model.DestinationDAO;

import javax.swing.*;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class DestinationPanel extends JPanel {
    // true = show all records when the tab opens; false = empty until the user clicks Search
    private static final boolean SHOW_ALL_ON_OPEN = true;
    private static final String NEW_TITLE = "New destination   (* = required)";

    private final DestinationDAO dao = new DestinationDAO();
    private List<Object[]> shown = new ArrayList<>();

    private final DefaultTableModel tableModel = new DefaultTableModel(
            new String[]{"Island Code", "Name", "Location", "Entrance Fee", "Status"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable table = new JTable(tableModel);

    private final JComboBox<String> filterBox = new JComboBox<>(new String[]{"All", "Open", "Closed"});
    private final JLabel resultLabel = Ui.hint(" ");

    private final Ui.HintField codeField = new Ui.HintField("e.g. BOR", 8);
    private final Ui.HintField nameField = new Ui.HintField("e.g. Boracay", 20);
    private final Ui.HintField locationField = new Ui.HintField("e.g. Aklan", 20);
    private final Ui.HintField feeField = new Ui.HintField("e.g. 150.00", 10);
    private final JComboBox<String> statusBox = new JComboBox<>(new String[]{"Open", "Closed"});

    private final TitledBorder formBorder = BorderFactory.createTitledBorder(NEW_TITLE);
    private final JPanel form = new JPanel(new GridBagLayout());

    private String selectedCode = null;

    public DestinationPanel() {
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        // top: find records
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.setBorder(BorderFactory.createTitledBorder("Find destinations"));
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
        Ui.addRow(form, 0, 0, "Island code*", codeField, "short code, 10 characters max (cannot be changed later)");
        Ui.addRow(form, 1, 0, "Destination name*", nameField, null);
        Ui.addRow(form, 2, 0, "Location*", locationField, "province or area");
        Ui.addRow(form, 3, 0, "Entrance fee*", feeField, "in pesos, use 0 if free");
        Ui.addRow(form, 4, 0, "Status*", statusBox, "Closed islands cannot be used in new routes");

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
        addBtn.addActionListener(e -> addDestination());
        updateBtn.addActionListener(e -> updateDestination());
        deleteBtn.addActionListener(e -> deleteDestination());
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
            shown = status.equals("All") ? dao.findAll() : dao.findByStatus(status);
            tableModel.setRowCount(0);
            for (Object[] r : shown) {
                double fee = (Double) r[3];
                tableModel.addRow(new Object[]{
                    r[0], r[1], r[2], fee == 0 ? "Free" : ReportStyle.peso(fee), r[4]});
            }
            resultLabel.setText("Showing " + shown.size()
                    + (status.equals("All") ? "" : " " + status.toLowerCase()) + " destination(s)");
        } catch (Exception ex) {
            Ui.error(this, ex);
        }
    }

    private void fillFormFromSelection() {
        int row = table.getSelectedRow();
        if (row < 0 || row >= shown.size()) {
            return;
        }
        Object[] r = shown.get(row);
        selectedCode = (String) r[0];
        codeField.setText(selectedCode);
        codeField.setEditable(false);
        nameField.setText((String) r[1]);
        locationField.setText((String) r[2]);
        feeField.setText(String.format("%.2f", (Double) r[3]));
        statusBox.setSelectedItem(r[4]);
        formBorder.setTitle("Editing destination " + selectedCode
                + "  -  change the fields, then click Update Selected");
        form.repaint();
    }

    // returns an error message, or null when the input is fine
    private String checkInput() {
        String code = codeField.getText().trim();
        String name = nameField.getText().trim();
        String location = locationField.getText().trim();
        String fee = feeField.getText().trim();

        if (code.isEmpty() || name.isEmpty() || location.isEmpty() || fee.isEmpty()) {
            return "Please fill in all fields marked with *.";
        }
        if (code.length() > 10) {
            return "Island code must be 10 characters or fewer.";
        }
        if (name.length() > 100 || location.length() > 100) {
            return "Name and location must be 100 characters or fewer.";
        }
        try {
            if (Double.parseDouble(fee) < 0) {
                return "Entrance fee cannot be negative.";
            }
        } catch (NumberFormatException e) {
            return "Entrance fee must be a number, for example 150.00 (use 0 if free).";
        }
        return null;
    }

    private void addDestination() {
        String error = checkInput();
        if (error != null) {
            Ui.warn(this, error);
            return;
        }
        try {
            String code = codeField.getText().trim().toUpperCase();
            if (dao.exists(code)) {
                Ui.warn(this, "Island code " + code + " already exists. Use a different code.");
                return;
            }
            dao.add(code, nameField.getText().trim(), locationField.getText().trim(),
                    Double.parseDouble(feeField.getText().trim()), (String) statusBox.getSelectedItem());
            Ui.info(this, "Destination added.");
            clearForm();
            filterBox.setSelectedIndex(0);
            loadTable();
        } catch (Exception ex) {
            Ui.error(this, ex);
        }
    }

    private void updateDestination() {
        if (selectedCode == null) {
            Ui.warn(this, "Select a destination from the table first.");
            return;
        }
        String error = checkInput();
        if (error != null) {
            Ui.warn(this, error);
            return;
        }
        try {
            boolean ok = dao.update(selectedCode, nameField.getText().trim(), locationField.getText().trim(),
                    Double.parseDouble(feeField.getText().trim()), (String) statusBox.getSelectedItem());
            if (!ok) {
                Ui.warn(this, "That destination no longer exists.");
                return;
            }
            Ui.info(this, "Destination updated.");
            clearForm();
            filterBox.setSelectedIndex(0);
            loadTable();
        } catch (Exception ex) {
            Ui.error(this, ex);
        }
    }

    private void deleteDestination() {
        if (selectedCode == null) {
            Ui.warn(this, "Select a destination from the table first.");
            return;
        }
        int choice = JOptionPane.showConfirmDialog(this,
                "Delete destination " + selectedCode + "?", "Confirm delete", JOptionPane.YES_NO_OPTION);
        if (choice != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            if (!dao.delete(selectedCode)) {
                Ui.warn(this, "That destination no longer exists.");
                return;
            }
            Ui.info(this, "Destination deleted.");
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
        codeField.setEditable(true);
        codeField.setText("");
        nameField.setText("");
        locationField.setText("");
        feeField.setText("");
        statusBox.setSelectedIndex(0);
        formBorder.setTitle(NEW_TITLE);
        form.repaint();
    }
}

