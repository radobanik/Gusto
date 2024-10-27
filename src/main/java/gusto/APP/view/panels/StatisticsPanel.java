package gusto.APP.view.panels;

import gusto.APP.model.tableModels.StatisticTableModel;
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

        // Make Statistics table un-clickable
        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                return;
            }
        });

        table.setAutoCreateRowSorter(true);
        table.setDefaultRenderer(Double.class, new PercentageRenderer());
        table.getRowSorter().toggleSortOrder(0);

        return new JScrollPane(table);
    }
}
