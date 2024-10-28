package gusto.APP.view.panels;

import gusto.APP.model.tableModels.StatisticTableModel;
import gusto.APP.renderers.CategoryBaseRenderer;
import gusto.APP.renderers.PercentageRenderer;
import gusto.APP.utils.ModelGenerator;
import gusto.BL.models.StatisticsDetailModel;

import javax.swing.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/**
 * Panel for Statistics tab
 */
public class StatisticsPanel extends JPanel {

    public StatisticsPanel() {
        var modelGenerator = new ModelGenerator();
        this.setLayout(new SpringLayout());

        var tableScrollPane = createCategoryStatisticsScrollPanel(modelGenerator.getStatistics());
        this.add(tableScrollPane);

        var tableWidth = ((JTable) tableScrollPane.getViewport().getView()).getColumnCount() * 200;

        var sl = (SpringLayout) this.getLayout();
        sl.putConstraint(SpringLayout.NORTH, tableScrollPane, 5, SpringLayout.NORTH, this);
        sl.putConstraint(SpringLayout.WEST, tableScrollPane, -tableWidth / 2, SpringLayout.HORIZONTAL_CENTER, this);
        sl.putConstraint(SpringLayout.EAST, tableScrollPane, tableWidth / 2, SpringLayout.HORIZONTAL_CENTER, this);
        sl.putConstraint(SpringLayout.SOUTH, tableScrollPane, -5, SpringLayout.SOUTH, this);

    }

    private JScrollPane createCategoryStatisticsScrollPanel(StatisticsDetailModel statistics) {
        var model = new StatisticTableModel(statistics.categoryStats());
        var table = new BasePanelTable(model);

        table.getColumnModel().getColumn(1).setCellRenderer(new CategoryBaseRenderer<String>());
        table.getColumnModel().getColumn(2).setCellRenderer(new CategoryBaseRenderer<Integer>());
        table.getColumnModel().getColumn(3).setCellRenderer(new PercentageRenderer());
        // Remove column with string representation of color (used for row color)
        table.removeColumn(table.getColumnModel().getColumn(0));

        // Make Statistics table un-clickable
        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                return;
            }
        });

        table.setAutoCreateRowSorter(true);
        table.getRowSorter().toggleSortOrder(1);

        return new JScrollPane(table);
    }
}
