package gusto.app.utils;

import javax.swing.*;
import java.net.URL;

public final class Icons {

    public static final Icon ADD_ICON = createIcon("/images/add.png");
    public static final Icon EDIT_ICON = createIcon("/images/edit.png");
    public static final Icon DELETE_ICON = createIcon("/images/delete.png");
    public static final Icon RECIPE_DETAIL_ICON = createIcon("/images/detail.png");

    public static final Icon IMPORT_ICON = createIcon("/images/import.png");
    public static final Icon EXPORT_ICON = createIcon("/images/export.png");
    public static final Icon QUIT_ICON = createIcon("/images/quit.png");

    public static final Icon ADD_CATEGORY = createIcon("/images/add_category.png");
    public static final Icon ADD_INGREDIENT = createIcon("/images/add_ingredient.png");
    public static final Icon ADD_RECIPE = createIcon("/images/add_recipe.png");
    public static final Icon ADD_UNIT = createIcon("/images/add_unit.png");

    private Icons() {
        throw new AssertionError("This class is not instantiable");
    }

    private static ImageIcon createIcon(String name) {
        URL url = Icons.class.getResource(name);
        if (url == null) {
            throw new IllegalArgumentException("Icon resource not found on classpath: " + name);
        }

        return new ImageIcon(url);
    }
}