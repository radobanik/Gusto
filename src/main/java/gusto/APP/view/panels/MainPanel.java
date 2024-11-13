package gusto.APP.view.panels;

import gusto.AppContext;
import gusto.BL.facades.RecipeFacade;
import gusto.BL.facades.factories.interfaces.FacadeFactory;

import javax.swing.*;
import javax.swing.event.ListSelectionEvent;
import java.awt.*;
import java.awt.event.MouseEvent;

/**
 * Main Panel used as a single tab inside JTabbedPane
 */
public class MainPanel extends JPanel {
    public final JPopupMenu popupMenu;
    public final JToolBar toolBar;
    public final JLabel footerLabel;
    public final JFrame frame;

    public Action addAction;
    public Action editAction;
    public Action deleteAction;

    public JScrollPane tableScrollPane;
    protected final FacadeFactory facadeFactory;

    protected int lastSelectedIndex = -1;

    public MainPanel(JFrame frame) {
        this.frame = frame;
        this.facadeFactory = AppContext.getClass(FacadeFactory.class);
        this.addAction = null;
        this.editAction = null;
        this.deleteAction = null;

        this.popupMenu = new JPopupMenu();
        this.toolBar = new JToolBar();
        toolBar.setLayout(new FlowLayout(FlowLayout.LEADING));

        this.setLayout(new SpringLayout());

        this.footerLabel = new JLabel();
        updateFooter();
    }

    /**
     * Update number of Recipes present (called after execution of Add and Delete actions)
     */
    public void updateFooter() {
        this.footerLabel.setText("Number of Recipes: " + facadeFactory.createFacade(RecipeFacade.class).getAll().discardError().get().size());
    }

    /**
     * Called from inheritors - unites setup of common and specific components inside a Panel
     * @param sl SpringLayout used in Panel
     */
    protected void organizeUI(SpringLayout sl) {
        this.popupMenu.add(addAction);
        this.popupMenu.add(editAction);
        this.popupMenu.add(deleteAction);

        this.add(toolBar);
        this.add(tableScrollPane);
        this.add(footerLabel);

        var tableWidth = ((JTable)tableScrollPane.getViewport().getView()).getColumnCount() * 200;

        sl.putConstraint(SpringLayout.NORTH, toolBar, 0, SpringLayout.NORTH, this);
        sl.putConstraint(SpringLayout.WEST, toolBar, 0, SpringLayout.WEST, this);
        sl.putConstraint(SpringLayout.EAST, toolBar, 0, SpringLayout.EAST, this);

        sl.putConstraint(SpringLayout.NORTH, tableScrollPane, 5, SpringLayout.SOUTH, toolBar);
        sl.putConstraint(SpringLayout.WEST, tableScrollPane, -tableWidth / 2, SpringLayout.HORIZONTAL_CENTER, this);
        sl.putConstraint(SpringLayout.EAST, tableScrollPane, tableWidth / 2, SpringLayout.HORIZONTAL_CENTER, this);
        sl.putConstraint(SpringLayout.HORIZONTAL_CENTER, tableScrollPane, 0, SpringLayout.HORIZONTAL_CENTER, this);

        sl.putConstraint(SpringLayout.SOUTH, tableScrollPane, -5, SpringLayout.NORTH, footerLabel);
        sl.putConstraint(SpringLayout.WEST, footerLabel, 5, SpringLayout.WEST, this);
        sl.putConstraint(SpringLayout.EAST, footerLabel, -5, SpringLayout.EAST, this);
        sl.putConstraint(SpringLayout.SOUTH, footerLabel, -5, SpringLayout.SOUTH, this);
    }

    /**
     * Method enables user to de-select a table row after clicking it the second time.
     * @param e Mouse event
     * @param table Current Table
     */
    protected void rowClicked(MouseEvent e, JTable table) {
        var selectedRow = table.getSelectedRow();
        var row = table.rowAtPoint(e.getPoint());
        var col = table.columnAtPoint(e.getPoint());

        // Clicked on same row second time || Clicked in table, but selected no entity
        if ((selectedRow == this.lastSelectedIndex) || (row == -1 && col == -1)) {
            table.clearSelection();
            this.lastSelectedIndex = -1;
            return;
        }
        this.lastSelectedIndex = selectedRow;
    }

    protected void rowSelectionChanged(ListSelectionEvent e) {
        var selectionModel = (DefaultListSelectionModel) e.getSource();

        this.editAction.setEnabled(selectionModel.getSelectedItemsCount() == 1);
        this.deleteAction.setEnabled(selectionModel.getSelectedItemsCount() >= 1);
    }
}
