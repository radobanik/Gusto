package gusto.APP.controller;

import com.github.sviperll.result4j.Result;
import gusto.APP.utils.utils;
import gusto.APP.view.dialogs.CategoryDialog;
import gusto.BL.facades.factories.interfaces.FacadeFactory;
import gusto.BL.facades.interfaces.ICategoryFacade;
import gusto.BL.models.CategoryModel;
import gusto.BL.models.IngredientModel;
import org.mapstruct.Context;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Controller;

import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.Optional;

@Controller
public class CategoryDialogController extends DatabaseModelDialogController<CategoryModel, CategoryDialog> {
    private CategoryModel categoryModel = null;
    private final ICategoryFacade categoryFacade;

    @Autowired
    public CategoryDialogController(FacadeFactory factory) {
        super(new CategoryDialog());
        categoryFacade = factory.createFacade(ICategoryFacade.class);
    }

    public boolean setModel(int id) {
        var result = categoryFacade.get(id);
        if (!(result instanceof Result.Success<CategoryModel, String> success)) {
            return false;
        }

        categoryModel = success.result();
        setViewValues();
        setColorPicker();
        return true;
    }

    private void setViewValues() {
        dialog.setName(categoryModel.name());
        dialog.setColor(utils.hexToColorConvertor(categoryModel.color()));
    }

    private void setColorPicker() {
        dialog.getColorBoxComponent().addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                dialog.setNormalBorder();
                ColorPickerController colorPicker = new ColorPickerController(dialog.getColor());
                Optional<Color> result = colorPicker.showDialog(null, "Select color");
                result.ifPresent(dialog::setColor);
            }

            @Override
            public void mouseEntered(MouseEvent e) {
                dialog.setHighlightBorder();
            }

            @Override
            public void mouseExited(MouseEvent e) {
                dialog.setNormalBorder();
            }
        });
    }

    @Override
    protected CategoryModel getEntity() {
        return categoryModel;
    }

    @Override
    public boolean validateAndSave() {
        return !dialog.getName().isEmpty();
    }
}
