package gusto.view.dialogs;

import gusto.controller.CategoryDialogController;

import javax.swing.*;
import java.awt.*;

public class ColorPickerDialog extends EntityDialog {
    private final JPanel panel = new JPanel();
    private final JColorChooser colorChooser = new JColorChooser();

    public ColorPickerDialog() {
        panel.add(colorChooser);
        add(panel);
    }

    public void setColor(Color color) {
        colorChooser.setColor(color);
    }
    public Color getColor() {
        return colorChooser.getColor();
    }
}
