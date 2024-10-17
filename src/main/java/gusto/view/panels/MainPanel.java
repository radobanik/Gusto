package gusto.view.panels;

import gusto.actions.AddAction;
import gusto.actions.DeleteAction;
import gusto.actions.EditAction;
import gusto.model.ModelType;

import javax.swing.*;
import java.awt.*;

public class MainPanel extends JPanel {
    /**
     * Main Panel of TabbedPane.
     */
    public Action addAction;
    public Action editAction;
    public Action deleteAction;

    public final JToolBar toolBar;

    public MainPanel(ModelType modelType) {
        this.addAction = new AddAction(null, modelType);
        this.editAction = new EditAction(null, modelType);
        this.deleteAction = new DeleteAction(null, modelType);

        this.setLayout(new SpringLayout());

        this.toolBar = createToolbar();
        this.add(this.toolBar);
        // Table
        var tableLabel = new JLabel("Table");
        this.add(tableLabel);

        // Specification of component spans in UI layout
        SpringLayout sl = (SpringLayout) this.getLayout();
        sl.putConstraint(SpringLayout.NORTH, toolBar, 0, SpringLayout.NORTH, this);
        sl.putConstraint(SpringLayout.WEST, toolBar, 0, SpringLayout.WEST, this);
        sl.putConstraint(SpringLayout.EAST, toolBar, 0, SpringLayout.EAST, this);

        sl.putConstraint(SpringLayout.NORTH, tableLabel, 10, SpringLayout.SOUTH, toolBar);
        sl.putConstraint(SpringLayout.WEST, tableLabel, 0, SpringLayout.WEST, this);
        sl.putConstraint(SpringLayout.EAST, tableLabel, 0, SpringLayout.EAST, this);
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
}
