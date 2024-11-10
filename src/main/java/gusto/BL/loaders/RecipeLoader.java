package gusto.BL.loaders;

import gusto.AppContext;
import gusto.BL.converters.DtoToModelConverter;
import gusto.BL.dtos.RecipeDataDto;
import gusto.BL.facades.UnitFacade;
import gusto.BL.facades.factories.interfaces.FacadeFactory;
import gusto.BL.models.RecipeDataModel;
import gusto.BL.models.UnitModel;
import gusto.BL.services.interfaces.DataExporterService;
import gusto.BL.services.interfaces.DataImporterService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.stream.Collectors;

@Component
public class RecipeLoader {

    private final DataImporterService importer;
    private final DataExporterService exporter;

    @Autowired
    public RecipeLoader(DataImporterService importer, DataExporterService exporter) {
        this.importer = importer;
        this.exporter = exporter;
    }

    public RecipeDataModel importRecipes(String path) throws Exception {

        var data = importer.importData(path, RecipeDataDto.class);

        var converter = new DtoToModelConverter(
                data.units(),
                data.categories(),
                data.ingredients()
        );

        var units = data.units().stream()
                .map(converter::convertUnit)
                .collect(Collectors.toList());

        var ff = AppContext.getClass(FacadeFactory.class);
        var unitF = ff.createFacade(UnitFacade.class);

        for(UnitModel unit : units)
            unitF.save(unit);

        return new RecipeDataModel(
                units,

                data.ingredients().stream()
                        .map(converter::convertIngredient)
                        .collect(Collectors.toList()),

                data.categories().stream()
                        .map(converter::convertCategory)
                        .collect(Collectors.toList()),

                data.recipes().stream()
                        .map(converter::convertRecipe)
                        .collect(Collectors.toList())
        );
    }





    public void exportRecipes(String path) {

    }

}
