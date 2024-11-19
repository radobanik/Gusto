package gusto.app.model.tableModels;

import gusto.app.model.Column;
import gusto.business.facades.StatisticsFacadeImpl;
import gusto.business.models.StatisticsListModel;

import javax.swing.table.AbstractTableModel;
import java.util.List;

public class StatisticsTableModel extends AbstractTableModel {

    private final List<Column<StatisticsListModel, ?>> columns = List.of(
            Column.readonly("Category color", String.class, StatisticsListModel::categoryColor),
            Column.readonly("Category name", String.class, StatisticsListModel::categoryName),
            Column.readonly("No. recipes", Integer.class, StatisticsListModel::recipeCount),
            Column.readonly("Percentage", Double.class, StatisticsListModel::percentage)
    );
    private final StatisticsFacadeImpl facade;
    private List<StatisticsListModel> statistics;

    public StatisticsTableModel(StatisticsFacadeImpl facade) {
        this.facade = facade;
        this.statistics = facade.getRecipeCountByCategory();
    }

    @Override
    public int getRowCount() {
        return statistics.size();
    }

    @Override
    public int getColumnCount() {
        return columns.size();
    }

    @Override
    public String getColumnName(int column) {
        return columns.get(column).getName();
    }

    @Override
    public Class<?> getColumnClass(int column) {
        return columns.get(column).getColumnType();
    }


    @Override
    public Object getValueAt(int rowIndex, int columnIndex) {
        StatisticsListModel entry = statistics.get(rowIndex);
        return columns.get(columnIndex).getValue(entry);
    }

    public void refresh() {
        statistics = facade.getRecipeCountByCategory();
        fireTableDataChanged();
    }
}
