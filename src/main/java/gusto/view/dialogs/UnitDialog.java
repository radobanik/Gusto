package gusto.view.dialogs;

import gusto.DAL.entity.Unit;
import gusto.DAL.entity.enums.BaseUnit;
import gusto.renderers.UnitComboBoxRenderer;
import net.miginfocom.swing.MigLayout;

import javax.swing.*;
import java.awt.*;

public class UnitDialog extends EntityDialog {
    private final JPanel panel = new JPanel(new MigLayout());
    private final JTextField unitName = new JTextField();
    private final JTextField unitBaseQuantity = new JTextField();
    private final JComboBox<BaseUnit> baseUnitsComboBox = new JComboBox<>();

    public UnitDialog() {
        setSize(new Dimension(300, 300));

        panel.add(new JLabel("Name:"), "grow");
        panel.add(unitName, "grow, wmin 150lp, wrap");

        panel.add(new JLabel("Quantity:"), "grow");
        panel.add(unitBaseQuantity, "grow, wmin 150lp");
        panel.add(baseUnitsComboBox, "grow, wmin 50lp");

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
