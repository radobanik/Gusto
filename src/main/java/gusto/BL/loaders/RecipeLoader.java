package gusto.BL.loaders;

import com.fasterxml.jackson.databind.deser.CreatorProperty;
import com.github.sviperll.result4j.Result;
import gusto.AppContext;
import gusto.BL.converters.DtoToModelConverter;
import gusto.BL.converters.ModelToDtoConverter;
import gusto.BL.dtos.RecipeDataDto;
import gusto.BL.facades.*;
import gusto.BL.facades.factories.interfaces.FacadeFactory;
import gusto.BL.mappers.RecipeMapper;
import gusto.BL.models.*;
import gusto.BL.services.interfaces.DataExporterService;
import gusto.BL.services.interfaces.DataImporterService;
import gusto.COMMON.utils.logger.interfaces.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.stream.Collectors;

@Component
public class RecipeLoader {

    private final Logger logger;

    private final DataImporterService importer;
    private final DataExporterService exporter;

    private UnitFacade unitFacade;
    private CategoryFacade categoryFacade;
    private IngredientFacade ingredientFacade;
    private RecipeFacade recipeFacade;
    private RecipeIngredientFacade recipeIngredientFacade;

    private FacadeFactory facadeFactory;

    @Autowired
    public RecipeLoader(Logger logger, DataImporterService importer, DataExporterService exporter, FacadeFactory facadeFactory) {
        this.logger = logger;
        this.importer = importer;
        this.exporter = exporter;

        this.facadeFactory = facadeFactory;

    }

    public RecipeDataModel importRecipes(String path, RecipeImportOptionsModel options) throws Exception {
        Init();

        try {
            var data = importer.importData(path, RecipeDataDto.class);

            var converter = new DtoToModelConverter(
                    data.units(),
                    data.categories(),
                    data.ingredients()
            );

            return insertIntoDb(converter.convertRecipeData(data), options);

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
        if (unitFacade == null) unitFacade = facadeFactory.createFacade(UnitFacade.class);
        if (categoryFacade == null) categoryFacade = facadeFactory.createFacade(CategoryFacade.class);
        if (ingredientFacade == null) ingredientFacade = facadeFactory.createFacade(IngredientFacade.class);
        if (recipeFacade == null) recipeFacade = facadeFactory.createFacade(RecipeFacade.class);
        if (recipeIngredientFacade == null) recipeIngredientFacade = facadeFactory.createFacade(RecipeIngredientFacade.class);
    }

    private RecipeDataModel insertIntoDb(RecipeDataModel recipeData, RecipeImportOptionsModel options) {
        Map<Integer, Integer> categoriesIdMap = new HashMap<>();
        Map<Integer, Integer> unitsIdMap = new HashMap<>();
        Map<Integer, Integer> ingredientsIdMap = new HashMap<>();
        Map<Integer, Integer> recipesIdMap = new HashMap<>();

        if (options.overWrite()) {
            for (var category : recipeData.categories()) {
                var saved = categoryFacade.save(category) instanceof Result.Success<CategoryModel, List<String>> success ? success.result() : null;
                categoriesIdMap.put(category.id(), saved.id());
            }

            for (var unit : recipeData.units()) {
                var saved = unitFacade.save(unit) instanceof Result.Success<UnitModel, List<String>> success ? success.result() : null;
                unitsIdMap.put(unit.id(), saved.id());
            }

            for (var ingredient : recipeData.ingredients()) {
                var saved = ingredientFacade.save(ingredient) instanceof Result.Success<IngredientModel, List<String>> success ? success.result() : null;
                ingredientsIdMap.put(ingredient.id(), saved.id());
            }

            for (var recipe : recipeData.recipes()) {
                List<RecipeIngredientModel> recipeIngredients = new ArrayList<>();
                var categoryId = categoriesIdMap.get(recipe.categoryId());
                if (categoryId == null)
                    throw new IllegalArgumentException("In Recipe " + recipe.name() + " was used unknown category id" + recipe.categoryId()); // todo handle error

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

                var savedRecipe = recipeFacade.save(updatedRecipe) instanceof Result.Success<RecipeDetailModel, List<String>> success ? success.result() : null;
                recipesIdMap.put(recipe.id(), savedRecipe.id());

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

                    recipeIngredientFacade.save(updatedIngredient);
                }
            }
        } else {
            // todo add data not overwrite (waiting for facade validation development)
        }

        return recipeData;
    }

    private RecipeDataModel fetchFromDb(RecipeFilterModel filter) {
        List<UnitModel> units = unitFacade.getAll() instanceof Result.Success<List<UnitModel>, String> success
                ? success.result()
                : List.of();

        List<CategoryModel> categories = categoryFacade.getAll() instanceof Result.Success<List<CategoryModel>, String> success
                ? success.result()
                : List.of();

        List<IngredientModel> ingredients = ingredientFacade.getAll() instanceof Result.Success<List<IngredientModel>, String> success
                ? success.result()
                : List.of();

        List<RecipeDetailModel> recipes = recipeFacade.getAll() instanceof Result.Success<List<RecipeListModel>, String> success
                ? success.result().stream()
                .map(x -> recipeFacade.get(x.id()) instanceof Result.Success<RecipeDetailModel, String> detailSuccess
                        ? detailSuccess.result()
                        : null)
                .collect(Collectors.toList())
                : List.of();

        // todo filter

        return new RecipeDataModel(
                units,
                ingredients,
                categories,
                recipes
        );
    }

}
