package gusto.app.view.panels;

import gusto.AppContext;
import gusto.app.view.interfaces.Refreshable;
import gusto.business.facades.RecipeFacadeImpl;
import gusto.business.facades.factories.interfaces.FacadeFactory;

import javax.swing.*;
import javax.swing.event.ListSelectionEvent;
import java.awt.*;
import java.awt.event.InputEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/**
 * Main Panel used as a single tab inside JTabbedPane
 */
public class MainPanel extends JPanel implements Refreshable {
    public final JPopupMenu popupMenu;
    public final JToolBar toolBar;
    public final JLabel footerLabel;
    public final JFrame frame;
    protected final FacadeFactory facadeFactory;
    public Action addAction;
    public Action editAction;
    public Action deleteAction;
    private boolean blockedUpdate = false;
    private boolean wasEdit = false;
    public JScrollPane tableScrollPane;
    public int lastSelectedIndex = -1;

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

        refresh();
    }

    /**
     * Called from inheritors - unites setup of common and specific components inside a Panel
     *
     * @param sl SpringLayout used in Panel
     */
    protected void organizeUI(SpringLayout sl) {
        this.popupMenu.add(editAction);
        this.popupMenu.add(deleteAction);

        this.add(toolBar);
        this.add(tableScrollPane);

        this.add(footerLabel);

        var tableWidth = ((JTable) tableScrollPane.getViewport().getView()).getColumnCount() * 200;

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
     *
     * @param e     Mouse event
     * @param table Current Table
     */
    protected void rowClicked(MouseEvent e, JTable table) {
        int clickedRow = table.rowAtPoint(e.getPoint());

        boolean isCtrlOrShift = (e.getModifiersEx() & (InputEvent.CTRL_DOWN_MASK | InputEvent.SHIFT_DOWN_MASK)) != 0;
        if (isCtrlOrShift || table.getSelectedRows().length != 1) {
            if (table.getSelectedRows().length == 1) {
                lastSelectedIndex = table.getSelectedRow();
            } else {
                lastSelectedIndex = -1;
            }
            return;
        }

        if (clickedRow == lastSelectedIndex) {
            table.clearSelection();
            lastSelectedIndex = -1;
        } else {
            lastSelectedIndex = clickedRow;
        }
    }

    protected void rowSelectionChanged(ListSelectionEvent e) {
        var selectionModel = (DefaultListSelectionModel) e.getSource();

        this.editAction.setEnabled(selectionModel.getSelectedItemsCount() == 1);
        this.deleteAction.setEnabled(selectionModel.getSelectedItemsCount() >= 1 && !blockedUpdate);
    }

    protected void setTableUnselect(JTable table) {
        tableScrollPane.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int clickedRow = table.rowAtPoint(e.getPoint());
                if (clickedRow == -1 || clickedRow >= table.getRowCount()) {
                    table.clearSelection();
                    lastSelectedIndex = -1;
                }
            }
        });

        this.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                table.clearSelection();
                lastSelectedIndex = -1;
            }
        });
    }

    @Override
    public void refresh() {
        this.footerLabel.setText("Number of Recipes: " + facadeFactory.createFacade(RecipeFacadeImpl.class).getAll().discardError().get().size());
    }

    public void blockUpdate(boolean block) {
        blockedUpdate = block;

        addAction.setEnabled(!block);
        deleteAction.setEnabled(!block);
    }

    public boolean isBlockedUpdate() {
        return blockedUpdate;
    }

    public void notifyEdit() {
        wasEdit = true;
    }

    public boolean consumeEdit() {
        boolean temp = wasEdit;
        wasEdit = false;
        return temp;
    }


}
