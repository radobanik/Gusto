package gusto.view.panels;

import gusto.model.CategoryTableModel;
import gusto.model.ModelType;

import javax.swing.*;

public class CategoryPanel extends MainPanel {
    public CategoryPanel() {
        super(ModelType.CATEGORY);

        var model = new CategoryTableModel(modelGenerator.getCategories());
        var table = new JTable(model);
        table.getSelectionModel().addListSelectionListener(this::rowSelectionChanged);
        table.setAutoCreateRowSorter(true);
        this.tableScrollPane = new JScrollPane(table);

        SpringLayout sl = (SpringLayout) this.getLayout();
        organizeUI(sl);
    }
}
