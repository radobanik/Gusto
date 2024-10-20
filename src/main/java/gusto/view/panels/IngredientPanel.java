package gusto.view.panels;

import gusto.BL.models.IngredientModel;
import gusto.model.IngredientTableModel;
import gusto.model.ModelType;

import javax.swing.*;

public class IngredientPanel extends MainPanel {
    public IngredientPanel() {
        super(ModelType.INGREDIENT);

        var model = new IngredientTableModel(modelGenerator.getIngredients());
        var table = new JTable(model);
        table.getSelectionModel().addListSelectionListener(this::rowSelectionChanged);
        table.setAutoCreateRowSorter(true);
        this.tableScrollPane = new JScrollPane(table);

        SpringLayout sl = (SpringLayout) this.getLayout();
        organizeUI(sl);
    };

}
