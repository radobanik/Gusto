package gusto.model.tableModels;

import gusto.controller.EntityDialogController;
import gusto.utils.ModelGenerator;

import javax.swing.table.AbstractTableModel;

public abstract class MainTableModel extends AbstractTableModel {

    public abstract EntityDialogController<?, ?> getDialog(ModelGenerator modelGenerator, Object baseInstance);

    public abstract Object getEntity(int row);
}
