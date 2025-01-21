package gusto.app.controller;

import gusto.app.view.dialogs.ColorPickerDialog;

import java.awt.*;

public class ColorPickerController extends ModelDialogController<Color, ColorPickerDialog> {

    public ColorPickerController(Color color) {
        super(new ColorPickerDialog());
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
