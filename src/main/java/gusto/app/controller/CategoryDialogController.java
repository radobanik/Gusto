package gusto.app.controller;

import com.github.sviperll.result4j.Result;
import gusto.AppContext;
import gusto.app.utils.utils;
import gusto.app.view.dialogs.CategoryDialog;
import gusto.business.facades.factories.interfaces.FacadeFactory;
import gusto.business.facades.interfaces.CategoryFacade;
import gusto.business.models.CategoryModel;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Component
@Scope("prototype")
public class CategoryDialogController extends DatabaseModelDialogController<CategoryModel, CategoryDialog> {
    private final FacadeFactory factory;
    private CategoryModel categoryModel = null;
    private CategoryFacade categoryFacade;

    @Autowired
    private CategoryDialogController(FacadeFactory factory) {

        super(new CategoryDialog());
        this.factory = factory;
    }

    public static CategoryDialogController build(boolean blockedUpdate) {
        CategoryDialogController categoryController = AppContext.getClass(CategoryDialogController.class);
        categoryController.init();
        categoryController.ok.setEnabled(!blockedUpdate);
        return categoryController;
    }

    private void init() {
        categoryFacade = factory.createFacade(CategoryFacade.class);
        setColorPicker();
    }

    public boolean setModel(int id) {
        var result = categoryFacade.get(id);
        if (!(result instanceof Result.Success<CategoryModel, String> success)) {
            return false;
        }

        categoryModel = success.result();
        setViewValues();
        return true;
    }

    public void setModel(CategoryModel categoryModel) {
        this.categoryModel = categoryModel;
        setViewValues();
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
        if (dialog.getName().isEmpty()) {
            showWarning("Category name can not be empty");
            return false;
        }

        String name = dialog.getName();
        String color = utils.colorToHexConvertor(dialog.getColor());

        CategoryModel model;
        Result<CategoryModel, List<String>> result;
        if (Objects.isNull(categoryModel)) {
            model = new CategoryModel(name, color);
            result = categoryFacade.save(model);
        } else {
            model = new CategoryModel(categoryModel.id(), name, color);
            result = categoryFacade.update(model);
        }

        if (result instanceof Result.Success<CategoryModel, List<String>> success) {
            categoryModel = success.result();
            return true;
        }

        showWarning(((Result.Error<CategoryModel, List<String>>) result).error().get(0));
        return false;
    }
}
