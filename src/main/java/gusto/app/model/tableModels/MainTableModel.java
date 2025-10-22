package gusto.app.model.tableModels;

import gusto.app.controller.ModelDialogController;
import gusto.app.view.interfaces.Refreshable;

import javax.swing.*;
import javax.swing.table.AbstractTableModel;
import java.util.List;

public abstract class MainTableModel extends AbstractTableModel implements Refreshable {

    public abstract ModelDialogController<?, ?> getDialog(Object baseInstance, boolean blockedUpdate);

    public abstract Object getEntity(int row);

    public abstract void addRow(Object instance);

    public abstract void updateRow(int row, Object instance);

    public abstract void deleteRows(List<Object> instances, JFrame parentFrame);
}
