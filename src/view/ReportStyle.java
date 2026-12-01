package view;

import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.text.DecimalFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class ReportStyle {
    private static final DecimalFormat MONEY = new DecimalFormat("'PHP' #,##0.00");

    public static String peso(double amount) {
        return MONEY.format(amount);
    }

    public static String stamp() {
        return "Generated on " + LocalDateTime.now()
                .format(DateTimeFormatter.ofPattern("MMM d, yyyy h:mm a"));
    }

    public static JTextArea summaryBox() {
        JTextArea box = new JTextArea(6, 40);
        box.setEditable(false);
        box.setLineWrap(true);
        box.setWrapStyleWord(true);
        box.setBackground(Theme.LIGHT);
        box.setBorder(BorderFactory.createTitledBorder("Report Summary"));
        return box;
    }

    public static void style(JTable table) {
        table.setRowHeight(26);
        table.setFillsViewportHeight(true);
        JTableHeader header = table.getTableHeader();
        header.setReorderingAllowed(false);
        header.setDefaultRenderer(new DefaultTableCellRenderer() {
            { setHorizontalAlignment(CENTER); setOpaque(true); }
            @Override
            public Component getTableCellRendererComponent(JTable t, Object v,
                    boolean sel, boolean foc, int r, int c) {
                super.getTableCellRendererComponent(t, v, false, false, r, c);
                setBackground(Theme.PRIMARY_DARK);
                setForeground(Color.WHITE);
                setFont(getFont().deriveFont(Font.BOLD));
                return this;
            }
        });
    }
}