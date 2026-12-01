package view;

import javax.swing.*;
import java.awt.*;

public class Theme {
    public static final Color OCEAN_DARK = new Color(0, 82, 98);
    public static final Color OCEAN = new Color(0, 121, 140);
    public static final Color SAND = new Color(250, 243, 224);
    public static final Color SAND_DARK = new Color(246, 238, 214);
    public static final Color CORAL = new Color(240, 128, 96);

    // older names that other files still use
    public static final Color PRIMARY = OCEAN;
    public static final Color PRIMARY_DARK = OCEAN_DARK;
    public static final Color LIGHT = new Color(226, 244, 246);

    public static void apply() {
        UIManager.put("nimbusBase", OCEAN_DARK);
        UIManager.put("control", SAND);
        UIManager.put("nimbusLightBackground", new Color(255, 253, 247));
        UIManager.put("nimbusSelectionBackground", CORAL);
        UIManager.put("Table.alternateRowColor", SAND_DARK);
        UIManager.put("defaultFont", new Font("Segoe UI", Font.PLAIN, 14));
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (Exception ignored) { }
    }
}