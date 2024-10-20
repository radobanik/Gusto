package gusto.view.panels;

import gusto.actions.AddAction;
import gusto.actions.DeleteAction;
import gusto.actions.EditAction;
import gusto.model.tableModels.CategoryTableModel;
import gusto.model.ModelType;

import javax.swing.*;

public class CategoryPanel extends MainPanel {
    public CategoryPanel() {
        super();

        var model = new CategoryTableModel(modelGenerator.getCategories());
        var table = new JTable(model);
        table.getSelectionModel().addListSelectionListener(this::rowSelectionChanged);
        table.setAutoCreateRowSorter(true);
        this.tableScrollPane = new JScrollPane(table);

        this.addAction = new AddAction(table);
        toolBar.add(this.addAction);
        this.editAction = new EditAction(table);
        this.editAction.setEnabled(false);
        toolBar.add(this.editAction);
        this.deleteAction = new DeleteAction(table);
        this.deleteAction.setEnabled(false);
        toolBar.add(deleteAction);

        table.setComponentPopupMenu(popupMenu);

        SpringLayout sl = (SpringLayout) this.getLayout();
        organizeUI(sl);
    }
}
