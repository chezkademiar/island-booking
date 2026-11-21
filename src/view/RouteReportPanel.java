package view;

import javax.swing.*;
import java.awt.*;

public class RouteReportPanel extends JPanel {
    public RouteReportPanel() {
        setLayout(new BorderLayout());
        add(new JLabel("Route Performance Report - Anthony builds this", SwingConstants.CENTER), BorderLayout.CENTER);
    }
}