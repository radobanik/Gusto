package gusto.APP.view.dialogs;

import net.miginfocom.swing.MigLayout;

import javax.swing.*;
import java.awt.*;

public class CategoryDialog extends EntityDialog {
    private final JPanel panel = new JPanel(new MigLayout());
    private final JTextField categoryName = new JTextField();
    private final JPanel colorBox = new JPanel();


    public CategoryDialog() {
        setSize(new Dimension(300, 300));

        panel.add(new JLabel("Name:"), "grow");
        panel.add(categoryName, "grow, wrap");

        panel.add(new JLabel("Color:"), "grow");

        panel.add(colorBox, "w 20!, h 20!");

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
        colorBox.setBackground(color);
        colorBox.setForeground(color);
    }

    public JPanel getColorBoxComponent() {
        return colorBox;
    }
}
