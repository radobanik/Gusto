package gusto.APP.controller;

import com.github.sviperll.result4j.Result;
import gusto.APP.view.dialogs.IngredientDialog;
import gusto.BL.facades.factories.FacadeFactoryImpl;
import gusto.BL.facades.factories.interfaces.FacadeFactory;
import gusto.BL.facades.interfaces.IIngredientFacade;
import gusto.BL.models.IngredientModel;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;

import java.util.List;

@Controller
public class IngredientDialogController extends DatabaseModelDialogController<IngredientModel, IngredientDialog> {
    private IngredientModel ingredientModel = null;
    private IIngredientFacade ingredientFacade;

    @Autowired
    public IngredientDialogController(FacadeFactory factory) {
        super(new IngredientDialog());
        ingredientFacade = factory.createFacade(IIngredientFacade.class);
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
        return !dialog.getName().isEmpty();
    }
}
