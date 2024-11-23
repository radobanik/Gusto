package gusto.app.model.tableModels;

import gusto.app.controller.ModelDialogController;

import javax.swing.table.AbstractTableModel;
import java.util.List;

public abstract class MainTableModel extends AbstractTableModel {

    public abstract ModelDialogController<?, ?> getDialog(Object baseInstance);

    public abstract Object getEntity(int row);

    public abstract void addRow(Object instance);

    public abstract void updateRow(int row, Object instance);

    public abstract void deleteRows(List<Object> instances);

    public abstract void refresh();
}
