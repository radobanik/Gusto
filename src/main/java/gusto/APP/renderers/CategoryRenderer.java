package gusto.APP.renderers;

import gusto.APP.utils.utils;
import gusto.BL.models.CategoryModel;

import javax.swing.*;
import java.awt.*;


public class CategoryRenderer extends ModelRenderer<CategoryModel> {

    public CategoryRenderer() {
        super(CategoryModel.class);
    }

    @Override
    protected void updateLabel(JLabel label, CategoryModel category) {
        if (category == null) {
            label.setText("---");
            label.setForeground(Color.LIGHT_GRAY);
        } else {
            label.setText(category.name());
            // Color c = utils.hexToColorConvertor(category.color());
            // label.setBackground(c);
            // label.setForeground(utils.getGoodForegroundColor(c));
        }
    }
}
