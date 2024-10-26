package gusto.APP.view.panels;

import gusto.APP.model.tableModels.StatisticTableModel;
import gusto.APP.renderers.PercentageRenderer;
import gusto.APP.utils.ModelGenerator;
import gusto.BL.models.StatisticsListModel;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;

public class StatisticsPanel extends JPanel {

    public StatisticsPanel() {
        var modelGenerator = new ModelGenerator();
        this.setLayout(new BorderLayout());

        var tableScrollPane = createCategoryStatisticsScrollPanel(modelGenerator.getStatistics());
        this.add(tableScrollPane, BorderLayout.CENTER);


    }

    private JScrollPane createCategoryStatisticsScrollPanel(List<StatisticsListModel> statistics) {
        var model = new StatisticTableModel(statistics);
        var table = new BasePanelTable(model);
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
