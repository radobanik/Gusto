package gusto.APP.controller;

import gusto.APP.view.dialogs.ColorPickerDialog;

import java.awt.*;

public class ColorPickerController extends ModelDialogController<Color, ColorPickerDialog> {
    private final Color color;

    public ColorPickerController(Color color) {
        super(new ColorPickerDialog());
        this.color = color;
        dialog.setColor(color);
    }

    @Override
    public Color getEntity() {
        return dialog.getColor();
    }

    @Override
    public boolean validateAndSave() {
        return true;
    }
}
