package gusto.app.model;

import gusto.business.models.RecipeFilterModel;

public record ExportModel(String path, RecipeFilterModel filterModel) {
}
