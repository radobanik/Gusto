package gusto.model;

import gusto.DAL.entity.Unit;

import javax.swing.*;
import java.util.List;

public class UnitListModel extends AbstractListModel<Unit> {
    private final List<Unit> units;

    public UnitListModel(List<Unit> units) {
        this.units = units;
    }

    @Override
    public int getSize() {
        return units.size();
    }

    @Override
    public Unit getElementAt(int index) {
        return units.get(index);
    }
}
