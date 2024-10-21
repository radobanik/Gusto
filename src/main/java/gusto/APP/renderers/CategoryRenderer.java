package gusto.APP.renderers;

import gusto.BL.models.CategoryModel;

import javax.swing.*;


public class CategoryRenderer extends ModelRenderer<CategoryModel> {

    public CategoryRenderer() {
        super(CategoryModel.class);
    }
    @Override
    protected void updateLabel(JLabel label, CategoryModel category) {
        if (category == null) {
            label.setText("---");
        }
        else {
            label.setText(category.name());
        }
    }
}
