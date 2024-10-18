package gusto.controller;

import gusto.DAL.entity.Category;
import gusto.view.dialogs.CategoryDialog;
import gusto.utils.utils;

import javax.swing.*;
import javax.swing.border.Border;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.Optional;

public class CategoryDialogController extends EntityDialogController<Category, CategoryDialog> {
    private final Category category;
    private static final Border highlightBorder = BorderFactory.createLineBorder(Color.BLACK, 2);
    private static final Border noneBorder = BorderFactory.createLineBorder(Color.BLACK, 0);

    public CategoryDialogController(Category category) {
        super(new CategoryDialog());
        this.category = category;
        setViewValues();
        setColorPicker();
    }

    private void setViewValues() {
        dialog.setName(category.getName());
        dialog.setColor(utils.hexToColorConvertor(category.getColor()));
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
    public Category getEntity() {
        category.setName(dialog.getName());
        category.setColor(utils.colorToHexConvertor(dialog.getColor()));
        return category;
    }

    @Override
    public boolean validate() {
        return !dialog.getName().isEmpty();
    }
}
