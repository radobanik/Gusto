package gusto.APP.model.tableModels;

import gusto.APP.controller.ModelDialogController;
import gusto.APP.utils.ModelGenerator;

import javax.swing.table.AbstractTableModel;
import java.util.List;

public abstract class MainTableModel extends AbstractTableModel {

    public abstract ModelDialogController<?, ?> getDialog(ModelGenerator modelGenerator, Object baseInstance);

    public abstract Object getEntity(int row);

    public abstract void addRow(Object instance);

    public abstract void updateRow(int row, Object instance);

    public abstract void deleteRows(List<Object> instances);

    public abstract void refresh();
}
