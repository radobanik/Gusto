package gusto.app.actions;

import gusto.AppContext;
import gusto.app.controller.RecipeDetailDialogController;
import gusto.app.model.tableModels.MainTableModel;
import gusto.app.utils.Icons;
import gusto.app.view.panels.MainPanel;
import gusto.business.facades.RecipeFacadeImpl;
import gusto.business.models.RecipeListModel;

import javax.swing.*;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;

public class RecipeDetailAction extends AbstractAction {

    private final JTable table;
    private final MainPanel mainPanel;

    public RecipeDetailAction(JTable table, MainPanel mainPanel) {
        super("Detail", Icons.RECIPE_DETAIL_ICON);
        this.table = table;
        this.mainPanel = mainPanel;

        putValue(SHORT_DESCRIPTION, "Add");
        putValue(MNEMONIC_KEY, KeyEvent.VK_A);
        putValue(ACCELERATOR_KEY, KeyStroke.getKeyStroke("ctrl N"));
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        int row = table.getSelectedRow();
        var rowIndex = table.convertRowIndexToModel(row);
        RecipeListModel instance = (RecipeListModel) ((MainTableModel) table.getModel()).getEntity(rowIndex);

        var detailInstance = AppContext.getClass(RecipeFacadeImpl.class).getByName(instance.name()).discardError().get();

        var dialogController = new RecipeDetailDialogController(detailInstance);
        dialogController.showDialog(null, "Detail");
    }
}
