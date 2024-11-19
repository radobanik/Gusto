package gusto.app.view.dialogs;

import net.miginfocom.swing.MigLayout;

import javax.swing.*;
import javax.swing.border.Border;
import java.awt.*;

public class CategoryDialog extends EntityDialog {
    private static final Border highlightBorder = BorderFactory.createLineBorder(Color.LIGHT_GRAY, 2);
    private static final Border normalBorder = BorderFactory.createLineBorder(Color.BLACK, 2);
    private final JPanel panel = new JPanel(new MigLayout());
    private final JTextField categoryName = new JTextField();
    private final JPanel colorBox = new JPanel();


    public CategoryDialog() {
        panel.add(new JLabel("Name: *"), "grow");
        panel.add(categoryName, "grow, wmin 150lp, wrap");

        panel.add(new JLabel("Color:"), "grow");

        panel.add(colorBox, "w 50!, h 50!");
        colorBox.setOpaque(true);
        setNormalBorder();
        colorBox.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        add(panel);
    }

    public String getName() {
        return categoryName.getText();
    }

    public void setName(String name) {
        categoryName.setText(name);
    }

    public Color getColor() {
        return colorBox.getBackground();
    }

    public void setColor(Color color) {
        Color c = new Color(color.getRGB());
        colorBox.setBackground(c);
    }

    public JPanel getColorBoxComponent() {
        return colorBox;
    }

    public void setNormalBorder() {
        colorBox.setBorder(normalBorder);
    }

    public void setHighlightBorder() {
        colorBox.setBorder(highlightBorder);
    }
}
