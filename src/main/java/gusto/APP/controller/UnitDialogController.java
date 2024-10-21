package gusto.APP.controller;

import gusto.BL.models.UnitModel;
import gusto.COMMON.enums.BaseUnit;
import gusto.APP.view.dialogs.UnitDialog;

import javax.swing.*;

public class UnitDialogController extends EntityDialogController<UnitModel, UnitDialog> {
    private final UnitModel unit;
    private final ComboBoxModel<BaseUnit> baseUnitModel = new DefaultComboBoxModel<>(BaseUnit.values());

    public UnitDialogController(UnitModel unit) {
        super(new UnitDialog());
        this.unit = unit;
        dialog.setBaseUnitsComboBoxModel(baseUnitModel);
        dialog.setName(unit.name());
        dialog.setBaseQuantity(unit.quantityBaseUnit());
        baseUnitModel.setSelectedItem(unit.baseUnit());
    }

    @Override
    public UnitModel getEntity() {
        String name = dialog.getName();
        BaseUnit baseUnit = (BaseUnit) baseUnitModel.getSelectedItem();
        double baseQuantity = Double.parseDouble(dialog.getBaseQuantity());
        return new UnitModel(unit.id(), name, baseUnit, baseQuantity);
    }

    @Override
    public boolean validate() {
        try {
            Double.parseDouble(dialog.getBaseQuantity());
            return !dialog.getName().isEmpty();
        }
        catch (NumberFormatException e) {
            return false;
        }
    }
}
