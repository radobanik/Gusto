package gusto.utils;

import java.awt.*;

import static java.lang.Math.pow;

public class utils {

    /**
     * Calculates contrast between backgroundColor and black/white,
     * chooses best fitting foreground color for best readability.
     * @param backgroundColor Category's background color
     * @return Best foreground(font) color.
     */
    public static Color getGoodForegroundColor(Color backgroundColor) {
        double lightLuminance = calculateLuminance(Color.white);
        double darkLuminance = calculateLuminance(Color.black);
        double currentColorLuminance = calculateLuminance(backgroundColor);


        double currentLight = (lightLuminance + 0.05) / (currentColorLuminance + 0.05);
        double currentDark = (currentColorLuminance + 0.05) / (darkLuminance + 0.05);

        if (currentLight > currentDark) {
            return Color.WHITE;
        }

        return Color.BLACK;
    }

    private static double calculateLuminance(Color color) {

        double[] srgb = new double[] {
                (double) color.getRed() /255,
                (double) color.getGreen() /255,
                (double) color.getBlue() /255
        };

        for (int i = 0; i < srgb.length; i++) {
            double c = srgb[i];

            if (c > 0.03928) {
                srgb[i] = pow((c + 0.055) / 1.055, 2.4);
            } else {
                srgb[i] = c / 12.92;
            }
        }


        return 0.2126*srgb[0] + 0.7152*srgb[1] + 0.0722*srgb[2];

    }
}
