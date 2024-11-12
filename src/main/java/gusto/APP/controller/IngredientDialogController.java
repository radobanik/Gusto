package gusto.APP.controller;

import com.github.sviperll.result4j.Result;
import gusto.APP.view.dialogs.IngredientDialog;
import gusto.AppContext;
import gusto.BL.facades.factories.FacadeFactoryImpl;
import gusto.BL.facades.factories.interfaces.FacadeFactory;
import gusto.BL.facades.interfaces.IIngredientFacade;
import gusto.BL.models.CategoryModel;
import gusto.BL.models.IngredientModel;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Controller;

import javax.swing.*;
import java.util.List;
import java.util.Objects;

@Controller
@Scope("prototype")
public class IngredientDialogController extends DatabaseModelDialogController<IngredientModel, IngredientDialog> {
    private IngredientModel ingredientModel = null;
    private IIngredientFacade ingredientFacade;
    private FacadeFactory factory;

    @Autowired
    private IngredientDialogController(FacadeFactory factory) {
        super(new IngredientDialog());
        this.factory = factory;
    }

    private void init() {
        ingredientFacade = factory.createFacade(IIngredientFacade.class);
    }

    public static IngredientDialogController build() {
        IngredientDialogController ingredientController = AppContext.getClass(IngredientDialogController.class);
        ingredientController.init();
        return ingredientController;
    }

    @Override
    protected IngredientModel getEntity() {
        return ingredientModel;
    }

    @Override
    public boolean setModel(int id) {
        var result = ingredientFacade.get(id);
        if (!(result instanceof Result.Success<IngredientModel, String> success)) {
            return false;
        }

        ingredientModel = success.result();
        dialog.setName(ingredientModel.name());
        dialog.setNutritionValue(ingredientModel.kcal());
        return true;
    }

    @Override
    public boolean validateAndSave() {
        String name = dialog.getName();
        int nutritionValue = dialog.getNutritionValue().intValue();

        if (name.isEmpty()) {
            showWarning("Ingredient name can not be empty");
            return false;
        }

        IngredientModel model;
        Result<IngredientModel, List<String>> result;
        if (Objects.isNull(ingredientModel)) {
            model = new IngredientModel(name, nutritionValue);
            result = ingredientFacade.save(model);
        } else {
            model = new IngredientModel(ingredientModel.id(), name, nutritionValue);
            result = ingredientFacade.update(model);
        }

        if (result instanceof Result.Success<IngredientModel, List<String>> success) {
            ingredientModel = success.result();
            return true;
        }

        showWarning(((Result.Error<IngredientModel, List<String>>) result).error().get(0));
        return false;

    }
}
