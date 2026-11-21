package view;

import javax.swing.*;
import java.awt.*;

public class RoutePanel extends JPanel {
    public RoutePanel() {
        setLayout(new BorderLayout());
        add(new JLabel("Routes - Anthony builds this", SwingConstants.CENTER), BorderLayout.CENTER);
    }
}
