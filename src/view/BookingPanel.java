package view;

import javax.swing.*;
import java.awt.*;

public class BookingPanel extends JPanel {
    public BookingPanel() {
        setLayout(new BorderLayout());
        add(new JLabel("Bookings - Chezka builds this", SwingConstants.CENTER), BorderLayout.CENTER);
    }
}
