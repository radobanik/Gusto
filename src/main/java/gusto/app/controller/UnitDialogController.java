package gusto.app.controller;

import com.github.sviperll.result4j.Result;
import gusto.AppContext;
import gusto.app.view.dialogs.UnitDialog;
import gusto.business.facades.factories.interfaces.FacadeFactory;
import gusto.business.facades.interfaces.UnitFacade;
import gusto.business.models.UnitModel;
import gusto.common.enums.BaseUnit;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Controller;

import javax.swing.*;
import java.util.List;
import java.util.Objects;

@Controller
@Scope("prototype")
public class UnitDialogController extends DatabaseModelDialogController<UnitModel, UnitDialog> {
    private final ComboBoxModel<BaseUnit> baseUnitModel = new DefaultComboBoxModel<>(BaseUnit.values());
    private final FacadeFactory factory;
    private UnitModel unitModel = null;
    private UnitFacade unitFacade;

    @Autowired
    private UnitDialogController(FacadeFactory factory) {
        super(new UnitDialog());
        this.factory = factory;
    }

    public static UnitDialogController build(boolean blockedUpdate) {
        UnitDialogController unitController = AppContext.getClass(UnitDialogController.class);
        unitController.init();
        unitController.ok.setEnabled(!blockedUpdate);
        return unitController;
    }

    private void init() {
        unitFacade = factory.createFacade(UnitFacade.class);
        dialog.setBaseUnitsComboBoxModel(baseUnitModel);
    }

    @Override
    protected UnitModel getEntity() {
        return unitModel;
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
        String name = dialog.getName();
        Double baseQuantity;

        if (name.isEmpty()) {
            showWarning("Unit name must be empty");
            return false;
        }
        try {
            baseQuantity = Double.parseDouble(dialog.getBaseQuantity());
            if (baseQuantity <= 0) {
                showWarning("Base quantity must be positive real number");
                return false;
            }
        } catch (NumberFormatException e) {
            showWarning("Base quantity must be positive real number");
            return false;
        }

        UnitModel model;
        Result<UnitModel, List<String>> result;
        if (Objects.isNull(unitModel)) {
            model = new UnitModel(name, (BaseUnit) baseUnitModel.getSelectedItem(), baseQuantity, false);
            result = unitFacade.save(model);
        } else {
            model = new UnitModel(unitModel.id(), name, (BaseUnit) baseUnitModel.getSelectedItem(), baseQuantity, false);
            result = unitFacade.update(model);
        }

        if (result instanceof Result.Success<UnitModel, List<String>> success) {
            unitModel = success.result();
            return true;
        }

        showWarning(((Result.Error<UnitModel, List<String>>) result).error().get(0));
        return false;
    }
}
