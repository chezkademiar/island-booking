package view;

import javax.swing.*;
import java.awt.*;

public class DestinationReportPanel extends JPanel {
    public DestinationReportPanel() {
        setLayout(new BorderLayout());
        add(new JLabel("Island Destination Report - Jacqui builds this", SwingConstants.CENTER), BorderLayout.CENTER);
    }
}
