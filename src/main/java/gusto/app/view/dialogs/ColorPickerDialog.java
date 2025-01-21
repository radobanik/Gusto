package gusto.app.view.dialogs;

import javax.swing.*;
import java.awt.*;

public class ColorPickerDialog extends EntityDialog {
    private final JColorChooser colorChooser = new JColorChooser();

    public ColorPickerDialog() {
        JPanel panel = new JPanel();
        panel.add(colorChooser);
        add(panel);
    }

    public Color getColor() {
        return colorChooser.getColor();
    }

    public void setColor(Color color) {
        colorChooser.setColor(color);
    }
}
