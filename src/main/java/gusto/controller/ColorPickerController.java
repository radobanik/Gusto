package gusto.controller;

import gusto.view.dialogs.ColorPickerDialog;

import java.awt.*;

public class ColorPickerController extends EntityDialogController<Color, ColorPickerDialog> {
    private Color color;

    public ColorPickerController(Color color) {
        super(new ColorPickerDialog());
        this.color = color;
        dialog.setColor(color);
    }

    public Color getEntity() {
        return dialog.getColor();
    }
}
