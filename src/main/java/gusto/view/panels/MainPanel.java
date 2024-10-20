package gusto.view.panels;

import gusto.DAL.database.interfaces.DbContext;
import gusto.actions.AddAction;
import gusto.actions.DeleteAction;
import gusto.actions.EditAction;
import gusto.model.ModelType;
import gusto.utils.ModelGenerator;

import javax.swing.*;
import javax.swing.event.ListSelectionEvent;
import java.awt.*;

public class MainPanel extends JPanel {
    /**
     * Main Panel of TabbedPane.
     */
    public Action addAction;
    public Action editAction;
    public Action deleteAction;

    private DbContext context;
    protected ModelGenerator modelGenerator = new ModelGenerator();

    public final JToolBar toolBar;
    public JScrollPane tableScrollPane;

    public MainPanel(ModelType modelType) {
        this.addAction = new AddAction(null, modelType);
        this.editAction = new EditAction(null, modelType);
        this.deleteAction = new DeleteAction(null, modelType);

        editAction.setEnabled(false);
        deleteAction.setEnabled(false);

        this.context = context;

        this.setLayout(new SpringLayout());

        this.toolBar = createToolbar();
    }

    protected void organizeUI(SpringLayout sl) {
        this.add(toolBar);
        this.add(tableScrollPane);

        sl.putConstraint(SpringLayout.NORTH, toolBar, 0, SpringLayout.NORTH, this);
        sl.putConstraint(SpringLayout.WEST, toolBar, 0, SpringLayout.WEST, this);
        sl.putConstraint(SpringLayout.EAST, toolBar, 0, SpringLayout.EAST, this);

        sl.putConstraint(SpringLayout.NORTH, tableScrollPane, 5, SpringLayout.SOUTH, toolBar);
        sl.putConstraint(SpringLayout.WEST, tableScrollPane, 5, SpringLayout.WEST, this);
        sl.putConstraint(SpringLayout.EAST, tableScrollPane, -5, SpringLayout.EAST, this);
        sl.putConstraint(SpringLayout.SOUTH, tableScrollPane, -5, SpringLayout.SOUTH, this);
    }

    private JToolBar createToolbar() {
        var toolbar = new JToolBar();
        toolbar.setLayout(new FlowLayout(FlowLayout.LEADING));
        toolbar.setBorder(BorderFactory.createMatteBorder(0, 0, 2, 0, new Color(200, 200, 200)));
        toolbar.add(addAction);
        toolbar.add(editAction);
        toolbar.add(deleteAction);
        toolbar.addSeparator();

        return toolbar;
    }

    protected void rowSelectionChanged(ListSelectionEvent e) {
        var selectionModel = (DefaultListSelectionModel) e.getSource();

        this.editAction.setEnabled(selectionModel.getSelectedItemsCount() == 1);
        this.deleteAction.setEnabled(selectionModel.getSelectedItemsCount() >= 1);
    }
}
