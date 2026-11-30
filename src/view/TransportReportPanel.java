package view;

import javax.swing.*;
import java.awt.*;

public class TransportReportPanel extends JPanel {
    public TransportReportPanel() {
        setLayout(new BorderLayout());
        add(new JLabel("Transport Utilization Report - Patrick builds this", SwingConstants.CENTER), BorderLayout.CENTER);
    }
}
