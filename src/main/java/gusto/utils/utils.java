package gusto.utils;

import java.awt.*;

public class utils {
    public static Color hexToColorConvertor(String hexColor) {
        int alpha = Integer.parseInt(hexColor.substring(1, 3), 16);  // Alpha
        int red = Integer.parseInt(hexColor.substring(3, 5), 16);    // Red
        int green = Integer.parseInt(hexColor.substring(5, 7), 16);  // Green
        int blue = Integer.parseInt(hexColor.substring(7, 9), 16);   // Blue

        return new Color(red, green, blue, alpha);
    }

    public static String colorToHexConvertor(Color color) {
        String hex = String.format("#%02x%02x%02x%02x", color.getAlpha(), color.getRed(),
                color.getGreen(), color.getBlue());

        return hex;
    }
}
