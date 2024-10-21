package gusto.APP.controller;

import gusto.APP.utils.utils;
import gusto.APP.view.dialogs.CategoryDialog;
import gusto.BL.models.CategoryModel;

import javax.swing.*;
import javax.swing.border.Border;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.Optional;

public class CategoryDialogController extends EntityDialogController<CategoryModel, CategoryDialog> {
    private static final Border highlightBorder = BorderFactory.createLineBorder(Color.BLACK, 2);
    private static final Border noneBorder = BorderFactory.createLineBorder(Color.BLACK, 0);
    private final CategoryModel category;

    public CategoryDialogController(CategoryModel category) {
        super(new CategoryDialog());
        this.category = category;
        setViewValues();
        setColorPicker();
    }

    private void setViewValues() {
        dialog.setName(category.name());
        dialog.setColor(utils.hexToColorConvertor(category.color()));
    }

    private void setColorPicker() {
        dialog.getColorBoxComponent().addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                ColorPickerController colorPicker = new ColorPickerController(dialog.getColor());
                Optional<Color> result = colorPicker.showDialog(dialog.getMainPanel(), "Select color");
                if (result.isPresent()) {
                    dialog.setColor(result.get());
                }
            }

            @Override
            public void mouseEntered(MouseEvent e) {

                dialog.getColorBoxComponent().setBorder(highlightBorder);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                dialog.getColorBoxComponent().setBorder(noneBorder);
            }
        });
    }

    @Override
    public CategoryModel getEntity() {
        return category;
    }

    @Override
    public boolean validate() {
        return !dialog.getName().isEmpty();
    }
}
