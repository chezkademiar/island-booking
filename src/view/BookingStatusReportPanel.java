package view;

import javax.swing.*;
import java.awt.*;

public class BookingStatusReportPanel extends JPanel {
    public BookingStatusReportPanel() {
        setLayout(new BorderLayout());
        add(new JLabel("Booking Status Report - Chezka builds this", SwingConstants.CENTER), BorderLayout.CENTER);
    }
}