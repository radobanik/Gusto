package gusto.app.utils;

import javax.swing.filechooser.FileFilter;
import java.awt.*;
import java.io.File;
import java.util.Collection;
import java.util.Optional;

import static java.lang.Math.pow;

public class utils {

    /**
     * Calculates contrast between backgroundColor and black/white,
     * chooses best fitting foreground color for best readability.
     *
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

        double[] srgb = new double[]{
                (double) color.getRed() / 255,
                (double) color.getGreen() / 255,
                (double) color.getBlue() / 255
        };

        for (int i = 0; i < srgb.length; i++) {
            double c = srgb[i];

            if (c > 0.03928) {
                srgb[i] = pow((c + 0.055) / 1.055, 2.4);
            } else {
                srgb[i] = c / 12.92;
            }
        }


        return 0.2126 * srgb[0] + 0.7152 * srgb[1] + 0.0722 * srgb[2];
    }

    public static Color hexToColorConvertor(String hexColor) {
        int red = Integer.parseInt(hexColor.substring(1, 3), 16);    // Red
        int green = Integer.parseInt(hexColor.substring(3, 5), 16);  // Green
        int blue = Integer.parseInt(hexColor.substring(5, 7), 16);   // Blue

        return new Color(red, green, blue);
    }

    public static String colorToHexConvertor(Color color) {
        String hex = String.format("#%02x%02x%02x", color.getRed(), color.getGreen(), color.getBlue());

        return hex;
    }

    public static <E> String optionalToString(Optional<E> optional) {
        if (optional.isEmpty()) {
            return "";
        }

        return optional.get().toString();
    }

    public static FileFilter createFileFilter(String extension) {
        return new FileFilter() {
            @Override
            public boolean accept(File file) {
                if (file.isDirectory()) {
                    return true;
                }

                return file.getName().toLowerCase().endsWith(extension);
            }

            @Override
            public String getDescription() {
                return String.format("Allowed extension: %s", extension);
            }
        };
    }

    public static FileFilter createFileFilter(Collection<String> extensions) {
        return new FileFilter() {
            @Override
            public boolean accept(File file) {
                if (file.isDirectory()) {
                    return true;
                }

                String fileName = file.getName().toLowerCase();
                return extensions.stream().anyMatch(fileName::endsWith);
            }

            @Override
            public String getDescription() {
                StringBuilder sb = new StringBuilder("Allowed extensions");
                boolean isStart = true;
                for (String e : extensions) {
                    if (!isStart) {
                        sb.append(", ");
                    }
                    sb.append(e);
                }

                return sb.toString();
            }
        };
    }
}
