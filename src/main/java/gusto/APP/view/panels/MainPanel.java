package gusto.APP.view.panels;

import gusto.DAL.database.interfaces.DbContext;
import gusto.APP.utils.ModelGenerator;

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

    public final JPopupMenu popupMenu;
    public final JToolBar toolBar;
    public JScrollPane tableScrollPane;

    public MainPanel() {
        this.addAction = null;
        this.editAction = null;
        this.deleteAction = null;

        this.context = context;

        this.setLayout(new SpringLayout());

        this.popupMenu = new JPopupMenu();

        this.toolBar = new JToolBar();
        toolBar.setLayout(new FlowLayout(FlowLayout.LEADING));
    }

    protected void organizeUI(SpringLayout sl) {
        this.popupMenu.add(addAction);
        this.popupMenu.add(editAction);
        this.popupMenu.add(deleteAction);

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
        toolBar.setBorder(BorderFactory.createMatteBorder(0, 0, 2, 0, new Color(200, 200, 200)));
        toolBar.add(addAction);
        toolBar.add(editAction);
        toolBar.add(deleteAction);
        toolBar.addSeparator();

        return toolBar;
    }

    protected void rowSelectionChanged(ListSelectionEvent e) {
        var selectionModel = (DefaultListSelectionModel) e.getSource();

        this.editAction.setEnabled(selectionModel.getSelectedItemsCount() == 1);
        this.deleteAction.setEnabled(selectionModel.getSelectedItemsCount() >= 1);
    }
}
