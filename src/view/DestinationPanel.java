package view;

import javax.swing.*;
import java.awt.*;

public class DestinationPanel extends JPanel {
    public DestinationPanel() {
        setLayout(new BorderLayout());
        add(new JLabel("Island Destinations - Jacqui builds this", SwingConstants.CENTER), BorderLayout.CENTER);
    }
}