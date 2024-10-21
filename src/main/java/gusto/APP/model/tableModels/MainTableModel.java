package gusto.APP.model.tableModels;

import gusto.APP.controller.EntityDialogController;
import gusto.APP.utils.ModelGenerator;

import javax.swing.table.AbstractTableModel;

public abstract class MainTableModel extends AbstractTableModel {

    public abstract EntityDialogController<?, ?> getDialog(ModelGenerator modelGenerator, Object baseInstance);

    public abstract Object getEntity(int row);
}
