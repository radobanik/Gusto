package gusto.controller;

import gusto.DAL.entity.Unit;
import gusto.DAL.entity.enums.BaseUnit;
import gusto.view.dialogs.UnitDialog;

import javax.swing.*;

public class UnitDialogController extends EntityDialogController<Unit, UnitDialog> {
    private final Unit unit;
    private final ComboBoxModel<BaseUnit> baseUnitModel = new DefaultComboBoxModel<>(BaseUnit.values());

    public UnitDialogController(Unit unit) {
        super(new UnitDialog());
        this.unit = unit;
        dialog.setBaseUnitsComboBoxModel(baseUnitModel);
        dialog.setName(unit.getName());
        dialog.setBaseQuantity(unit.getQuantityBaseUnit());
        baseUnitModel.setSelectedItem(unit.getBaseUnit());
    }

    @Override
    public Unit getEntity() {
        unit.setName(dialog.getName());
        unit.setBaseUnit((BaseUnit) baseUnitModel.getSelectedItem());
        unit.setQuantityBaseUnit(Double.parseDouble(dialog.getBaseQuantity()));
        return unit;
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
