package gusto.app.view.panels;

import gusto.AppContext;
import gusto.app.model.tableModels.StatisticsTableModel;
import gusto.app.renderers.CategoryBaseRenderer;
import gusto.app.renderers.PercentageRenderer;
import gusto.app.view.interfaces.Refreshable;
import gusto.business.facades.StatisticsFacadeImpl;

import javax.swing.*;

/**
 * Panel for Statistics tab
 */
public class StatisticsPanel extends JPanel implements Refreshable {

    private final StatisticsFacadeImpl facade;
    private StatisticsTableModel model;

    public StatisticsPanel() {

        this.facade = AppContext.getClass(StatisticsFacadeImpl.class);
        this.setLayout(new SpringLayout());

        var tableScrollPane = createCategoryStatisticsScrollPanel();
        this.add(tableScrollPane);

        var tableWidth = ((JTable) tableScrollPane.getViewport().getView()).getColumnCount() * 200;

        var sl = (SpringLayout) this.getLayout();
        sl.putConstraint(SpringLayout.NORTH, tableScrollPane, 5, SpringLayout.NORTH, this);
        sl.putConstraint(SpringLayout.WEST, tableScrollPane, -tableWidth / 2, SpringLayout.HORIZONTAL_CENTER, this);
        sl.putConstraint(SpringLayout.EAST, tableScrollPane, tableWidth / 2, SpringLayout.HORIZONTAL_CENTER, this);
        sl.putConstraint(SpringLayout.SOUTH, tableScrollPane, -5, SpringLayout.SOUTH, this);

    }

    private JScrollPane createCategoryStatisticsScrollPanel() {
        this.model = new StatisticsTableModel(facade);
        var table = new BasePanelTable(model);

        table.getColumnModel().getColumn(1).setCellRenderer(new CategoryBaseRenderer<>(String.class));
        table.getColumnModel().getColumn(2).setCellRenderer(new CategoryBaseRenderer<>(Integer.class));
        table.getColumnModel().getColumn(3).setCellRenderer(new PercentageRenderer());
        // Remove column with string representation of color (used for row color)
        table.removeColumn(table.getColumnModel().getColumn(0));

        // Set table un-clickable
        table.setRowSelectionAllowed(false);
        table.setColumnSelectionAllowed(false);
        table.setCellSelectionEnabled(false);

        table.setAutoCreateRowSorter(true);
        table.getRowSorter().toggleSortOrder(1);

        return new JScrollPane(table);
    }

    public void refresh() {
        model.refresh();
    }
}
