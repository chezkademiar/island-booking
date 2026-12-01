package view;

import javax.swing.*;
import java.awt.*;
import java.sql.SQLIntegrityConstraintViolationException;
import java.text.ParseException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.Calendar;
import java.util.Date;

/** Shared helpers: hint text boxes, date/time pickers, form rows, message popups. */
public class Ui {
    private static final ZoneId ZONE = ZoneId.systemDefault();

    // ---------- text box that shows gray example text while empty ----------
    public static class HintField extends JTextField {
        private final String hint;

        public HintField(String hint, int columns) {
            super(columns);
            this.hint = hint;
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (getText().isEmpty()) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                        RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                g2.setColor(new Color(150, 150, 150));
                g2.setFont(getFont().deriveFont(Font.ITALIC));
                FontMetrics fm = g2.getFontMetrics();
                int y = (getHeight() - fm.getHeight()) / 2 + fm.getAscent();
                g2.drawString(hint, getInsets().left + 2, y);
                g2.dispose();
            }
        }
    }

    // ---------- date and time pickers (no format to remember) ----------
    public static JSpinner dateSpinner() {
        JSpinner s = new JSpinner(new SpinnerDateModel(new Date(), null, null, Calendar.DAY_OF_MONTH));
        JSpinner.DateEditor editor = new JSpinner.DateEditor(s, "yyyy-MM-dd");
        s.setEditor(editor);
        editor.getTextField().setColumns(8);
        return s;
    }

    public static JSpinner timeSpinner() {
        Date eight = Date.from(LocalDate.now().atTime(8, 0).atZone(ZONE).toInstant());
        JSpinner s = new JSpinner(new SpinnerDateModel(eight, null, null, Calendar.MINUTE));
        JSpinner.DateEditor editor = new JSpinner.DateEditor(s, "HH:mm");
        s.setEditor(editor);
        editor.getTextField().setColumns(4);
        return s;
    }

    private static void commit(JSpinner s) {
        try {
            s.commitEdit();
        } catch (ParseException ignored) {
            // keeps the last valid value
        }
    }

    public static LocalDate toDate(JSpinner s) {
        commit(s);
        return ((Date) s.getValue()).toInstant().atZone(ZONE).toLocalDate();
    }

    public static LocalTime toTime(JSpinner s) {
        commit(s);
        return ((Date) s.getValue()).toInstant().atZone(ZONE).toLocalTime().withSecond(0).withNano(0);
    }

    public static String dateText(JSpinner s) {
        return toDate(s).toString();   // yyyy-MM-dd
    }

    public static String timeText(JSpinner s) {
        return toTime(s).toString();   // HH:mm
    }

    public static void setDate(JSpinner s, LocalDate d) {
        s.setValue(Date.from(d.atStartOfDay(ZONE).toInstant()));
    }

    public static void setTime(JSpinner s, LocalTime t) {
        s.setValue(Date.from(LocalDate.now().atTime(t).atZone(ZONE).toInstant()));
    }

    // ---------- small labels and form rows ----------
    public static JLabel hint(String text) {
        JLabel l = new JLabel(text);
        l.setFont(l.getFont().deriveFont(Font.ITALIC, 11f));
        l.setForeground(new Color(110, 110, 110));
        return l;
    }

    private static JLabel label(String text) {
        if (text.endsWith("*")) {
            return new JLabel("<html>" + text.substring(0, text.length() - 1)
                    + " <font color='#D9534F'>*</font></html>");
        }
        return new JLabel(text);
    }

    /** Adds "label: [field] hint" to a GridBagLayout form. block 0 = left half, block 1 = right half. */
    public static void addRow(JPanel form, int row, int block, String label, JComponent field, String hintText) {
        GridBagConstraints g = new GridBagConstraints();
        g.gridy = row;
        g.insets = new Insets(4, 8, 4, 8);
        g.anchor = GridBagConstraints.WEST;

        g.gridx = block * 2;
        form.add(label(label), g);

        JPanel cell = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        cell.setOpaque(false);
        cell.add(field);
        if (hintText != null) {
            cell.add(Box.createHorizontalStrut(8));
            cell.add(hint(hintText));
        }
        g.gridx = block * 2 + 1;
        g.weightx = 1;
        g.fill = GridBagConstraints.HORIZONTAL;
        form.add(cell, g);
    }

    // ---------- message popups ----------
    public static void info(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "Success", JOptionPane.INFORMATION_MESSAGE);
    }

    public static void warn(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "Please check", JOptionPane.WARNING_MESSAGE);
    }

    public static void error(Component parent, Exception ex) {
        String message;
        if (ex instanceof IllegalArgumentException) {
            message = ex.getMessage();
        } else if (ex instanceof SQLIntegrityConstraintViolationException) {
            message = "This conflicts with related records (for example a duplicate code, or a record "
                    + "already used by bookings or routes).";
        } else {
            message = "Database error: " + ex.getMessage();
        }
        JOptionPane.showMessageDialog(parent, message, "Error", JOptionPane.ERROR_MESSAGE);
    }
}