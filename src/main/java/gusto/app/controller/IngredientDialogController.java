package gusto.app.controller;

import com.github.sviperll.result4j.Result;
import gusto.AppContext;
import gusto.app.view.dialogs.IngredientDialog;
import gusto.business.facades.factories.interfaces.FacadeFactory;
import gusto.business.facades.interfaces.IngredientFacade;
import gusto.business.models.IngredientModel;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Controller;

import java.util.List;
import java.util.Objects;

@Controller
@Scope("prototype")
public class IngredientDialogController extends DatabaseModelDialogController<IngredientModel, IngredientDialog> {
    private final FacadeFactory factory;
    private IngredientModel ingredientModel = null;
    private IngredientFacade ingredientFacade;

    @Autowired
    private IngredientDialogController(FacadeFactory factory) {
        super(new IngredientDialog());
        this.factory = factory;
    }

    public static IngredientDialogController build(boolean blockedUpdate) {
        IngredientDialogController ingredientController = AppContext.getClass(IngredientDialogController.class);
        ingredientController.init();
        ingredientController.ok.setEnabled(!blockedUpdate);
        return ingredientController;
    }

    private void init() {
        ingredientFacade = factory.createFacade(IngredientFacade.class);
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
        String nutritionStringValue = dialog.getNutritionValue();

        if (name.isEmpty()) {
            showWarning("Ingredient name can not be empty");
            return false;
        }

        if (nutritionStringValue.isEmpty()) {
            showWarning("Nutrition value must be entered");
            return false;
        }

        int nutritionValue;
        try {
            nutritionValue = Integer.parseInt(nutritionStringValue);
        } catch (NumberFormatException e) {
            showWarning("Nutrition value must be number");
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
