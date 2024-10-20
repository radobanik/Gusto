package gusto.view.panels;

import gusto.DAL.database.interfaces.DbContext;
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

    private DbContext context;

    public final JToolBar toolBar;
    public JScrollPane scrollPane;

    public MainPanel(ModelType modelType) {
        this.addAction = new AddAction(null, modelType);
        this.editAction = new EditAction(null, modelType);
        this.deleteAction = new DeleteAction(null, modelType);

        editAction.setEnabled(false);
        deleteAction.setEnabled(false);

        this.context = context;

        this.setLayout(new SpringLayout());

        this.toolBar = createToolbar();
        this.add(this.toolBar);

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
