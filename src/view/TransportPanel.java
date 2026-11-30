package view;

import javax.swing.*;
import java.awt.*;

public class TransportPanel extends JPanel {
    public TransportPanel() {
        setLayout(new BorderLayout());
        add(new JLabel("Transport - Patrick builds this", SwingConstants.CENTER), BorderLayout.CENTER);
    }
}
