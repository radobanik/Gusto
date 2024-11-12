package gusto.APP.view.panels;

import gusto.APP.model.tableModels.StatisticsTableModel;
import gusto.APP.renderers.CategoryBaseRenderer;
import gusto.APP.renderers.PercentageRenderer;
import gusto.APP.utils.ModelGenerator;
import gusto.AppContext;
import gusto.BL.facades.StatisticsFacade;
import gusto.BL.facades.factories.interfaces.FacadeFactory;
import gusto.BL.facades.interfaces.IStatisticsFacade;
import gusto.BL.models.StatisticsDetailModel;

import javax.swing.*;

/**
 * Panel for Statistics tab
 */
public class StatisticsPanel extends JPanel {

    private final StatisticsFacade facade;
    private StatisticsTableModel model;

    public StatisticsPanel(FacadeFactory facadeFactory) {

        this.facade = AppContext.getClass(StatisticsFacade.class);
        this.setLayout(new SpringLayout());

        var tableScrollPane = createCategoryStatisticsScrollPanel(facade.getStatisticsDetail());
        this.add(tableScrollPane);

        var tableWidth = ((JTable) tableScrollPane.getViewport().getView()).getColumnCount() * 200;

        var sl = (SpringLayout) this.getLayout();
        sl.putConstraint(SpringLayout.NORTH, tableScrollPane, 5, SpringLayout.NORTH, this);
        sl.putConstraint(SpringLayout.WEST, tableScrollPane, -tableWidth / 2, SpringLayout.HORIZONTAL_CENTER, this);
        sl.putConstraint(SpringLayout.EAST, tableScrollPane, tableWidth / 2, SpringLayout.HORIZONTAL_CENTER, this);
        sl.putConstraint(SpringLayout.SOUTH, tableScrollPane, -5, SpringLayout.SOUTH, this);

    }

    private JScrollPane createCategoryStatisticsScrollPanel(StatisticsDetailModel statistics) {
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
