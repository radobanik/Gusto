package gusto.business.loaders;

import com.github.sviperll.result4j.Result;
import gusto.AppContext;
import gusto.business.converters.DtoToModelConverter;
import gusto.business.converters.ModelToDtoConverter;
import gusto.business.dtos.RecipeDataDto;
import gusto.business.facades.*;
import gusto.business.facades.factories.interfaces.FacadeFactory;
import gusto.business.models.*;
import gusto.business.services.interfaces.DataExporterService;
import gusto.business.services.interfaces.DataImporterService;
import gusto.common.utils.logger.interfaces.Logger;
import gusto.app.model.ImportMode;
import gusto.persistence.database.exceptions.BackupException;
import gusto.persistence.database.interfaces.DbBackupManager;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.*;

@Component
public class RecipeLoader {

    private final Logger logger;

    private final DataImporterService importer;
    private final DataExporterService exporter;

    private UnitFacadeImpl unitFacadeImpl;
    private CategoryFacadeImpl categoryFacadeImpl;
    private IngredientFacadeImpl ingredientFacadeImpl;
    private RecipeFacadeImpl recipeFacadeImpl;
    private RecipeIngredientFacadeImpl recipeIngredientFacadeImpl;

    private FacadeFactory facadeFactory;

    @Autowired
    public RecipeLoader(Logger logger, DataImporterService importer, DataExporterService exporter, FacadeFactory facadeFactory) {
        this.logger = logger;
        this.importer = importer;
        this.exporter = exporter;

        this.facadeFactory = facadeFactory;

    }

    public RecipeDataModel importRecipes(String path, ImportMode options, boolean backup) throws Exception {
        Init();
        DbBackupManager backupManager = AppContext.getClass(DbBackupManager.class);
        if (!backup && options == ImportMode.ABORT) {
            backupManager.backup();
        }
        try {
            var data = importer.importData(path, RecipeDataDto.class);

            var converter = new DtoToModelConverter(
                    data.units(),
                    data.categories(),
                    data.ingredients()
            );

            RecipeDataModel res = insertIntoDb(converter.convertRecipeData(data), options);
            if (res == null && !backup) {
                backupManager.restore();
            }
            return res;
        } catch (Exception e) {
            logger.logError(e.getMessage());
            throw e;
        }
    }

    public void exportRecipes(String path, RecipeFilterModel filter) {
        Init();

        try {
            var converter = new ModelToDtoConverter();
            var recipeData = converter.convertRecipeData(fetchFromDb(filter));
            exporter.exportData(path, RecipeDataDto.class, recipeData);
        } catch (Exception e) {
            logger.logError(e.getMessage());
            throw new RuntimeException(e);
        }
    }

    private void Init() {
        if (unitFacadeImpl == null) unitFacadeImpl = facadeFactory.createFacade(UnitFacadeImpl.class);
        if (categoryFacadeImpl == null) categoryFacadeImpl = facadeFactory.createFacade(CategoryFacadeImpl.class);
        if (ingredientFacadeImpl == null)
            ingredientFacadeImpl = facadeFactory.createFacade(IngredientFacadeImpl.class);
        if (recipeFacadeImpl == null) recipeFacadeImpl = facadeFactory.createFacade(RecipeFacadeImpl.class);
        if (recipeIngredientFacadeImpl == null)
            recipeIngredientFacadeImpl = facadeFactory.createFacade(RecipeIngredientFacadeImpl.class);
    }

    private RecipeDataModel insertIntoDb(RecipeDataModel recipeData, ImportMode options) {
        Map<Integer, Integer> categoriesIdMap = insertIntoDbCategory(recipeData.categories(), options);
        Map<Integer, Integer> unitsIdMap = insertIntoDbUnit(recipeData.units(), options);
        Map<Integer, Integer> ingredientsIdMap = insertIntoDbIngredient(recipeData.ingredients(), options);

        if (categoriesIdMap == null || unitsIdMap == null || ingredientsIdMap == null) {
            return null;
        }

        boolean res = insertIntoDbRecipe(
                recipeData.recipes(),
                options,
                categoriesIdMap,
                unitsIdMap,
                ingredientsIdMap
        );

        if (!res) {
            return null;
        }

        // todo fetch db
        return recipeData;
    }

    private Map<Integer, Integer> insertIntoDbCategory(List<CategoryModel> categories, ImportMode options) {
        Map<Integer, Integer> idMap = new HashMap<>();

        for (var category : categories) {
            var exists = categoryFacadeImpl.getByName(category.name());
            CategoryModel categoryModel;

            if (exists instanceof Result.Success<CategoryModel, String> success) {
                var existing = success.result();

                if (options == ImportMode.ABORT) {
                    return null;
                }
                if (options == ImportMode.OVERWRITE) {
                    var updatedModel = new CategoryModel(
                            existing.id(),
                            category.name(),
                            category.color()
                    );

                    var updated = categoryFacadeImpl.update(updatedModel);
                    if (!(updated instanceof Result.Success<CategoryModel, List<String>>))
                        throw new IllegalArgumentException(((Result.Error<CategoryModel, List<String>>) updated).error().get(0));
                }

                categoryModel = success.result();
            } else {
                var saved = categoryFacadeImpl.save(category);

                if (!(saved instanceof Result.Success<CategoryModel, List<String>> saveSuccess)) {
                    throw new IllegalArgumentException(((Result.Error<CategoryModel, List<String>>) saved).error().get(0));
                }

                categoryModel = saveSuccess.result();
            }

            idMap.put(category.id(), categoryModel.id());
        }

        return idMap;
    }

    private Map<Integer, Integer> insertIntoDbUnit(List<UnitModel> units, ImportMode options) {
        Map<Integer, Integer> idMap = new HashMap<>();

        for (var unit : units) {
            var exists = unitFacadeImpl.getByName(unit.name());
            UnitModel unitModel;

            if (exists instanceof Result.Success<UnitModel, String> success) {
                var existing = success.result();

                if (unit.isBaseUnit() && options == ImportMode.ABORT) {
                    idMap.put(unit.id(), existing.id());
                    continue;
                }

                if (options == ImportMode.ABORT) {
                    return null;
                }

                if (options == ImportMode.OVERWRITE) {
                    var updatedModel = new UnitModel(
                            existing.id(),
                            unit.name(),
                            unit.baseUnit(),
                            unit.quantityBaseUnit(),
                            unit.isBaseUnit()
                    );

                    var updated = unitFacadeImpl.update(updatedModel);
                    if (!(updated instanceof Result.Success<UnitModel, List<String>>))
                        throw new IllegalArgumentException(((Result.Error<UnitModel, List<String>>) updated).error().get(0));
                }

                unitModel = success.result();
            } else {
                var saved = unitFacadeImpl.save(unit);

                if (!(saved instanceof Result.Success<UnitModel, List<String>> saveSuccess)) {
                    throw new IllegalArgumentException(((Result.Error<UnitModel, List<String>>) saved).error().get(0));
                }

                unitModel = saveSuccess.result();
            }

            idMap.put(unit.id(), unitModel.id());
        }

        return idMap;
    }

    private Map<Integer, Integer> insertIntoDbIngredient(List<IngredientModel> ingredients, ImportMode options) {
        Map<Integer, Integer> idMap = new HashMap<>();

        for (var ingredient : ingredients) {
            var exists = ingredientFacadeImpl.getByName(ingredient.name());
            IngredientModel ingredientModel;

            if (exists instanceof Result.Success<IngredientModel, String> success) {
                var existing = success.result();

                if (options == ImportMode.ABORT) {
                    return null;
                }

                if (options == ImportMode.OVERWRITE) {
                    var updatedModel = new IngredientModel(
                            existing.id(),
                            ingredient.name(),
                            ingredient.kcal()
                    );

                    var updated = ingredientFacadeImpl.update(updatedModel);
                    if (!(updated instanceof Result.Success<IngredientModel, List<String>>))
                        throw new IllegalArgumentException(((Result.Error<IngredientModel, List<String>>) updated).error().get(0));
                }

                ingredientModel = success.result();
            } else {
                var saved = ingredientFacadeImpl.save(ingredient);

                if (!(saved instanceof Result.Success<IngredientModel, List<String>> saveSuccess)) {
                    throw new IllegalArgumentException(((Result.Error<IngredientModel, List<String>>) saved).error().get(0));
                }

                ingredientModel = saveSuccess.result();
            }

            idMap.put(ingredient.id(), ingredientModel.id());
        }

        return idMap;
    }

    private boolean insertIntoDbRecipe(List<RecipeDetailModel> recipes, ImportMode options,
                                    Map<Integer, Integer> categoriesIdMap, Map<Integer, Integer> unitsIdMap,
                                    Map<Integer, Integer> ingredientsIdMap) {

        for (var recipe : recipes) {
            var exists = recipeFacadeImpl.getByName(recipe.name());

            if (exists instanceof Result.Success<RecipeDetailModel, String> success) {
                var existing = success.result();

                if (options == ImportMode.ABORT) {
                    return false;
                }

                if (options == ImportMode.OVERWRITE) {

                    var categoryId = categoriesIdMap.get(recipe.categoryId());
                    if (categoryId == null)
                        throw new IllegalArgumentException("In Recipe " + recipe.name() + " was used unknown category id" + recipe.categoryId());

                    existing.recipeIngredients().forEach(r -> recipeIngredientFacadeImpl.delete(r.id()));
                    var allNewIngredients = new ArrayList<RecipeIngredientModel>();

                    for (var recipeIngredient : recipe.recipeIngredients()) {

                        var unitId = unitsIdMap.get(recipeIngredient.unitId());
                        if (unitId == null)
                            throw new IllegalArgumentException("In Recipe " + recipe.name() + " was unknown unit id" + recipeIngredient.unitId());

                        var ingredientId = ingredientsIdMap.get(recipeIngredient.ingredientId());
                        if (ingredientId == null)
                            throw new IllegalArgumentException("In Recipe " + recipe.name() + " was unknown ingredient id" + recipeIngredient.ingredientId());

                        var newIngredient = new RecipeIngredientModel(
                                null,
                                ingredientId,
                                null,
                                existing.id(),
                                recipeIngredient.quantity(),
                                null,
                                unitId
                        );

                        var savedRecipeIngredient = recipeIngredientFacadeImpl.save(newIngredient);
                        if (!(savedRecipeIngredient instanceof Result.Success<RecipeIngredientModel, List<String>>)) {
                            throw new IllegalArgumentException(((Result.Error<RecipeIngredientModel, List<String>>) savedRecipeIngredient).error().get(0));
                        }

                        allNewIngredients.add(newIngredient);
                    }

                    var updatedModel = new RecipeDetailModel(
                            existing.id(),
                            recipe.name(),
                            recipe.description(),
                            allNewIngredients,
                            null,
                            recipe.categoryId(),
                            recipe.instructions(),
                            recipe.portions(),
                            recipe.preparationTime(),
                            recipe.lastChange()
                    );

                    var updated = recipeFacadeImpl.update(updatedModel);
                    if (!(updated instanceof Result.Success<RecipeDetailModel, List<String>>))
                        throw new IllegalArgumentException(((Result.Error<RecipeDetailModel, List<String>>) updated).error().get(0));
                }

            } else {
                List<RecipeIngredientModel> recipeIngredients = new ArrayList<>();
                var categoryId = categoriesIdMap.get(recipe.categoryId());
                if (categoryId == null)
                    throw new IllegalArgumentException("In Recipe " + recipe.name() + " was used unknown category id" + recipe.categoryId());

                var updatedRecipe = new RecipeDetailModel(
                        recipe.name(),
                        recipe.description(),
                        recipeIngredients,
                        null,
                        categoryId,
                        recipe.instructions(),
                        recipe.portions(),
                        recipe.preparationTime(),
                        recipe.lastChange()
                );

                var saved = recipeFacadeImpl.save(updatedRecipe);

                if (!(saved instanceof Result.Success<RecipeDetailModel, List<String>> success)) {
                    throw new IllegalArgumentException(((Result.Error<RecipeDetailModel, List<String>>) saved).error().get(0));
                }

                var savedRecipe = success.result();

                for (var recipeIngredient : recipe.recipeIngredients()) {
                    var unitId = unitsIdMap.get(recipeIngredient.unitId());
                    if (unitId == null)
                        throw new IllegalArgumentException("In Recipe " + recipe.name() + " was unknown unit id" + recipeIngredient.unitId());

                    var ingredientId = ingredientsIdMap.get(recipeIngredient.ingredientId());
                    if (ingredientId == null)
                        throw new IllegalArgumentException("In Recipe " + recipe.name() + " was unknown ingredient id" + recipeIngredient.ingredientId());

                    var updatedIngredient = new RecipeIngredientModel(
                            null,
                            ingredientId,
                            null,
                            savedRecipe.id(),
                            recipeIngredient.quantity(),
                            null,
                            unitId
                    );

                    var savedRecipeIngredient = recipeIngredientFacadeImpl.save(updatedIngredient);
                    if (!(savedRecipeIngredient instanceof Result.Success<RecipeIngredientModel, List<String>>)) {
                        throw new IllegalArgumentException(((Result.Error<RecipeIngredientModel, List<String>>) savedRecipeIngredient).error().get(0));
                    }
                }
            }
        }

        return true;
    }

    private RecipeDataModel fetchFromDb(RecipeFilterModel filter) {
        if (filter == null) {
            List<UnitModel> units = unitFacadeImpl.getAll() instanceof Result.Success<List<UnitModel>, String> success
                    ? success.result()
                    : List.of();

            List<CategoryModel> categories = categoryFacadeImpl.getAll() instanceof Result.Success<List<CategoryModel>, String> success
                    ? success.result()
                    : List.of();

            List<IngredientModel> ingredients = ingredientFacadeImpl.getAll() instanceof Result.Success<List<IngredientModel>, String> success
                    ? success.result()
                    : List.of();

            List<RecipeDetailModel> recipes = recipeFacadeImpl.getAll() instanceof Result.Success<List<RecipeListModel>, String> success
                    ? success.result().stream()
                    .map(x -> recipeFacadeImpl.get(x.id()) instanceof Result.Success<RecipeDetailModel, String> detailSuccess
                            ? detailSuccess.result()
                            : null)
                    .toList()
                    : List.of();

            return new RecipeDataModel(
                    units,
                    ingredients,
                    categories,
                    recipes
            );
        }

        List<RecipeDetailModel> recipes = recipeFacadeImpl.getFiltered(filter) instanceof Result.Success<List<RecipeDetailModel>, String> success
                ? success.result()
                : List.of();

        HashSet<CategoryModel> categories = new HashSet<>();
        HashSet<UnitModel> units = new HashSet<>();
        HashSet<IngredientModel> ingredients = new HashSet<>();

        recipes.forEach(r -> categories.add(r.category()));
        recipes.forEach(r -> r.recipeIngredients().forEach(ri -> units.add(ri.unit())));
        recipes.forEach(r -> r.recipeIngredients().forEach(ri -> ingredients.add(ri.ingredient())));

        return new RecipeDataModel(
                new ArrayList<>(units),
                new ArrayList<>(ingredients),
                new ArrayList<>(categories),
                recipes
        );
    }

}
