package gusto.app.model;

import gusto.business.models.RecipeIngredientModel;
import gusto.business.models.UnitModel;

import javax.swing.table.AbstractTableModel;
import javax.swing.table.TableModel;
import java.lang.reflect.Method;
import java.util.*;
import java.util.function.Consumer;
import java.util.function.Function;

public class RecipeIngredientsTableModel extends AbstractTableModel implements TableModel {
    private final List<RecipeIngredientModel> recipeIngredients = new ArrayList<>();
    private final List<Column<RecipeIngredientModel, ?>> columns = new ArrayList<>();
    private Function<RecipeIngredientModel, Boolean> inlineEditListener = null;
    private Runnable successfulInlineEditListener = null;

    public RecipeIngredientsTableModel(Collection<RecipeIngredientModel> ingredients, boolean editable, boolean computeInBaseUnits) {
        this.recipeIngredients.addAll(ingredients);
        if (editable) {
            setEditableColumns();
        } else {
            setReadonlyColumns(computeInBaseUnits);
        }
    }

    private void setEditableColumns() {
        columns.addAll(List.of(
                Column.readonly("Name", String.class, recipeIngredient -> recipeIngredient.ingredient().name()),
                // We use record, quite hard to easily edit properties
                Column.editable("Quantity", Double.class, RecipeIngredientModel::quantity, (e, t) -> {
                    Double newValue;
                    try {
                        newValue = Double.parseDouble((String) t);
                    } catch (NumberFormatException exc) {
                        return;
                    }
                    int idx = recipeIngredients.indexOf(e);
                    RecipeIngredientModel rim = new RecipeIngredientModel(e.id(), e.ingredient(), e.ingredientId(), e.recipe(), e.recipeId(), newValue, e.unit(), e.unitId());
                    if (Objects.isNull(inlineEditListener) || inlineEditListener.apply(rim)) {
                        updateRow(rim, idx);
                        if (successfulInlineEditListener != null) {
                            successfulInlineEditListener.run();
                        }
                    }
                }),
                Column.editable("Unit", UnitModel.class, RecipeIngredientModel::unit, (e, t) -> {
                    int idx = recipeIngredients.indexOf(e);
                    UnitModel um = (UnitModel) t;
                    RecipeIngredientModel rim = new RecipeIngredientModel(e.id(), e.ingredient(), e.ingredientId(), e.recipe(), e.recipeId(), e.quantity(), um, um.id());
                    if (Objects.isNull(inlineEditListener) || inlineEditListener.apply(rim)) {
                        updateRow(rim, idx);
                        if (successfulInlineEditListener != null) {
                            successfulInlineEditListener.run();
                        }
                    }
                })
        ));
    }

    private void setReadonlyColumns(boolean computeInBaseUnits) {
        columns.addAll(List.of(
                Column.readonly("Name", String.class, recipeIngredient -> recipeIngredient.ingredient().name()),
                Column.readonly("Quantity", Double.class, computeInBaseUnits ? i -> i.quantity() * i.unit().quantityBaseUnit() : RecipeIngredientModel::quantity),
                Column.readonly("Unit", UnitModel.class, RecipeIngredientModel::unit)
        ));
    }

    public void setInlineEditListener(Function<RecipeIngredientModel, Boolean> function) {
        this.inlineEditListener = function;
    }

    public void setSuccessfulInlineEditListener(Runnable runnable) {
        this.successfulInlineEditListener = runnable;
    }

    @Override
    public int getRowCount() {
        return recipeIngredients.size();
    }

    @Override
    public int getColumnCount() {
        return columns.size();
    }

    @Override
    public Object getValueAt(int rowIndex, int columnIndex) {
        var ingredient = recipeIngredients.get(rowIndex);
        return columns.get(columnIndex).getValue(ingredient);
    }

    @Override
    public String getColumnName(int columnIndex) {
        return columns.get(columnIndex).getName();
    }

    @Override
    public Class<?> getColumnClass(int columnIndex) {
        return columns.get(columnIndex).getColumnType();
    }

    @Override
    public boolean isCellEditable(int rowIndex, int columnIndex) {
        return columns.get(columnIndex).isEditable();
    }

    @Override
    public void setValueAt(Object value, int rowIndex, int columnIndex) {
        if (value != null) {
            var recipeIngredient = getEntity(rowIndex);
            columns.get(columnIndex).setValue(value, recipeIngredient);
            updateRow(recipeIngredient);
        }
    }

    public void addRow(RecipeIngredientModel ingredient) {
        int newRowIndex = recipeIngredients.size();
        recipeIngredients.add(ingredient);
        fireTableRowsInserted(newRowIndex, newRowIndex);
    }

    public void updateRow(RecipeIngredientModel ingredient) {
        int rowIndex = recipeIngredients.indexOf(ingredient);
        fireTableRowsUpdated(rowIndex, rowIndex);
    }

    public void updateRow(RecipeIngredientModel ingredient, int rowIndex) {
        recipeIngredients.set(rowIndex, ingredient);
        fireTableRowsUpdated(rowIndex, rowIndex);
    }

    public void deleteRow(int rowIndex) {
        recipeIngredients.remove(rowIndex);
        fireTableRowsDeleted(rowIndex, rowIndex);
    }

    public int getRowIndex(RecipeIngredientModel ingredient) {
        return recipeIngredients.indexOf(ingredient);
    }

    public List<RecipeIngredientModel> getList() {
        return Collections.unmodifiableList(recipeIngredients);
    }

    public RecipeIngredientModel getEntity(int rowIndex) {
        return recipeIngredients.get(rowIndex);
    }
}
