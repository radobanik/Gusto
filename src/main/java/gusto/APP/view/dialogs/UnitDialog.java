package gusto.APP.view.dialogs;

import gusto.APP.renderers.BaseUnitRenderer;
import gusto.COMMON.enums.BaseUnit;
import net.miginfocom.swing.MigLayout;

import javax.swing.*;
import java.awt.*;

public class UnitDialog extends EntityDialog {
    private final JPanel panel = new JPanel(new MigLayout());
    private final JTextField unitName = new JTextField();
    private final JTextField unitBaseQuantity = new JTextField();
    private final JComboBox<BaseUnit> baseUnitsComboBox = new JComboBox<>();

    public UnitDialog() {
        panel.add(new JLabel("Name: *"), "grow");
        panel.add(unitName, "grow, wmin 150lp, wrap");

        panel.add(new JLabel("Quantity: *"), "grow");
        panel.add(unitBaseQuantity, "grow, wmin 150lp");
        panel.add(baseUnitsComboBox, "grow, wmin 50lp");
        baseUnitsComboBox.setRenderer(new BaseUnitRenderer(false));

        add(panel);
    }

    public String getName() {
        return unitName.getText();
    }

    public void setName(String name) {
        unitName.setText(name);
    }

    public String getBaseQuantity() {
        return unitBaseQuantity.getText();
    }

    public void setBaseQuantity(double quantity) {
        unitBaseQuantity.setText(Double.toString(quantity));
    }

    public void setBaseUnitsComboBoxModel(ComboBoxModel<BaseUnit> baseUnitModel) {
        baseUnitsComboBox.setModel(baseUnitModel);
    }
}
