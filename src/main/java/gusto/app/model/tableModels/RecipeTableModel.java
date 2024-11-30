package gusto.app.model.tableModels;

import com.github.sviperll.result4j.Result;
import gusto.AppContext;
import gusto.app.controller.ModelDialogController;
import gusto.app.controller.RecipeDialogController;
import gusto.app.model.Column;
import gusto.business.facades.IngredientFacadeImpl;
import gusto.business.facades.RecipeFacadeImpl;
import gusto.business.facades.factories.interfaces.FacadeFactory;
import gusto.business.models.CategoryModel;
import gusto.business.models.RecipeDetailModel;
import gusto.business.models.RecipeFilterModel;
import gusto.business.models.RecipeListModel;

import javax.swing.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

public class RecipeTableModel extends MainTableModel {

    private final List<Column<RecipeListModel, ?>> columns = List.of(
            Column.readonly("Name", String.class, RecipeListModel::name),
            Column.readonly("Preparation time", Integer.class, RecipeListModel::preparationTime),
            Column.readonly("Portions", Integer.class, RecipeListModel::portions),
            Column.readonly("Nutrition value", Double.class, this::computeNutritionValue),
            Column.readonly("Category", CategoryModel.class, RecipeListModel::category)
    );
    private final RecipeFacadeImpl facade;
    private List<RecipeListModel> recipes;

    public RecipeFilterModel filterModel;
    public boolean hasFilter;

    public RecipeTableModel(FacadeFactory facadeFactory) {
        this.facade = facadeFactory.createFacade(RecipeFacadeImpl.class);
        var recipes = facade.getAll();
        if (recipes.discardError().isPresent()) {
            this.recipes = recipes.discardError().get();
        } else {
            this.recipes = new ArrayList<>();
        }

        this.filterModel = new RecipeFilterModel(
                new ArrayList<>(),
                null,
                Optional.empty(), Optional.empty(),
                Optional.empty(), Optional.empty()
        );
        hasFilter = false;
    }

    @Override
    public int getRowCount() {
        return recipes.size();
    }

    @Override
    public int getColumnCount() {
        return columns.size();
    }

    @Override
    public Object getValueAt(int rowIndex, int columnIndex) {
        RecipeListModel recipe = recipes.get(rowIndex);
        return columns.get(columnIndex).getValue(recipe);
    }

    @Override
    public String getColumnName(int column) {
        return columns.get(column).getName();
    }

    @Override
    public Class<?> getColumnClass(int column) {
        return columns.get(column).getColumnType();
    }

    public RecipeListModel getRecipe(int row) {
        return recipes.get(row);
    }

    @Override
    public ModelDialogController<?, ?> getDialog(Object baseInstance) {
        var instance = (RecipeListModel) baseInstance;
        var controller = RecipeDialogController.build();
        if (instance != null) {
            controller.setModel(instance.id());
        }

        return controller;
    }

    @Override
    public Object getEntity(int row) {
        return recipes.get(row);
    }

    @Override
    public void addRow(Object instance) {
        recipes.add((RecipeListModel) instance);
        fireTableRowsInserted(recipes.size() - 1, recipes.size() - 1);
    }

    @Override
    public void updateRow(int row, Object instance) {
        recipes = facade.getAll().discardError().get();
        fireTableCellUpdated(recipes.size() - 1, recipes.size() - 1);
    }

    @Override
    public void deleteRows(List<Object> instances, JFrame parentFrame) {
        for (Object o : instances) {
            RecipeListModel instance = (RecipeListModel) o;
            var response = facade.delete(instance.id());
            if (response.isError()) {
                var message = String.format(((Result.Error<Void,String>) response).error());
                JOptionPane.showMessageDialog(parentFrame, message, "Error", JOptionPane.WARNING_MESSAGE);
                return;
            }
        }
        recipes = facade.getAll().discardError().get();
        fireTableDataChanged();
    }

    @Override
    public void refresh() {
        List<String> recipeDetails =  facade.getFiltered(this.filterModel).discardError().get().stream().map(RecipeDetailModel::name).toList();
        recipes = facade.getAll().discardError().get();
        if (hasFilter) {
            recipes = recipes.stream().filter(r -> recipeDetails.contains(r.name())).collect(Collectors.toList());
        }
        fireTableDataChanged();
    }

    public void resetFilter() {
        this.filterModel = new RecipeFilterModel(
                new ArrayList<>(),
                null,
                Optional.empty(), Optional.empty(),
                Optional.empty(), Optional.empty()
        );
        hasFilter = false;
        this.refresh();
    }

    double computeNutritionValue(RecipeListModel rlm) {
        Result<Double, String> result = facade.getOverallNutritionValue(rlm.id());
        if (result instanceof Result.Success<Double, String> success) {
            return success.result();
        }

        return 0;
    }
}
