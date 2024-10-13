package gusto.utils;

import javax.swing.Icon;
import javax.swing.ImageIcon;
import java.awt.image.BufferedImage;
import java.net.URL;

public final class Icons {

    public static final Icon ADD_ICON = createIcon("/add_sign.png");
//    public static final Icon EDIT_ICON = createIcon("/.png");
    public static final Icon DELETE_ICON = createIcon("/delete.png");
    public static final Icon QUIT_ICON = createIcon("/quit.png");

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