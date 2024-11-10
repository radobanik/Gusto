package gusto.APP.controller;

import com.github.sviperll.result4j.Result;
import gusto.APP.view.dialogs.UnitDialog;
import gusto.BL.facades.factories.interfaces.FacadeFactory;
import gusto.BL.facades.interfaces.IUnitFacade;
import gusto.BL.models.IngredientModel;
import gusto.BL.models.UnitModel;
import gusto.COMMON.enums.BaseUnit;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;

import javax.swing.*;

@Controller
public class UnitDialogController extends DatabaseModelDialogController<UnitModel, UnitDialog> {
    private UnitModel unitModel = null;
    private final IUnitFacade unitFacade;

    private final ComboBoxModel<BaseUnit> baseUnitModel = new DefaultComboBoxModel<>(BaseUnit.values());

    @Autowired
    public UnitDialogController(FacadeFactory factory) {
        super(new UnitDialog());
        unitFacade = factory.createFacade(IUnitFacade.class);
        dialog.setBaseUnitsComboBoxModel(baseUnitModel);
    }

    @Override
    protected UnitModel getEntity() {
        String name = dialog.getName();
        BaseUnit baseUnit = (BaseUnit) baseUnitModel.getSelectedItem();
        double baseQuantity = Double.parseDouble(dialog.getBaseQuantity());
        return new UnitModel(unitModel.id(), name, baseUnit, baseQuantity, false);
    }

    @Override
    public boolean setModel(int id) {
        var result = unitFacade.get(id);
        if (!(result instanceof Result.Success<UnitModel, String> success)) {
            return false;
        }

        unitModel = success.result();
        dialog.setName(unitModel.name());
        dialog.setBaseQuantity(unitModel.quantityBaseUnit());
        baseUnitModel.setSelectedItem(unitModel.baseUnit());
        return true;
    }

    @Override
    public boolean validateAndSave() {
        try {
            Double.parseDouble(dialog.getBaseQuantity());
            return !dialog.getName().isEmpty();
        } catch (NumberFormatException e) {
            return false;
        }
    }
}
