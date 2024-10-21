package gusto.APP.view.panels;

import gusto.APP.utils.utils;

import javax.swing.*;
import java.awt.*;
import java.util.HashMap;
import java.util.Map;

public class StatisticsPanel extends JPanel {
    public StatisticsPanel() {
        this.setLayout(new BorderLayout());

        // Create a HashMap to store food categories and their corresponding unique colors
        Map<String, String> categoryColorMap = new HashMap<>();

        // Map each category to a unique color
        categoryColorMap.put("Fruits", "#FF6347");        // Tomato
        categoryColorMap.put("Vegetables", "#32CD32");    // LimeGreen
        categoryColorMap.put("Dairy", "#FFFACD");         // LemonChiffon
        categoryColorMap.put("Meat", "#8B0000");          // DarkRed
        categoryColorMap.put("Grains", "#F5DEB3");        // Wheat
        categoryColorMap.put("Seafood", "#4682B4");       // SteelBlue
        categoryColorMap.put("Nuts", "#D2691E");          // Chocolate
        categoryColorMap.put("Seeds", "#FFD700");         // Gold
        categoryColorMap.put("Beverages", "#8A2BE2");     // BlueViolet
        categoryColorMap.put("Snacks", "#FF4500");        // OrangeRed
        categoryColorMap.put("Sweets", "#FF69B4");        // HotPink
        categoryColorMap.put("Spices", "#FF8C00");        // DarkOrange
        categoryColorMap.put("Herbs", "#228B22");         // ForestGreen
        categoryColorMap.put("Baked Goods", "#DEB887");   // BurlyWood
        categoryColorMap.put("Pasta", "#F4A460");         // SandyBrown
        categoryColorMap.put("Rice", "#FFF8DC");          // Cornsilk
        categoryColorMap.put("Cereals", "#DAA520");       // GoldenRod
        categoryColorMap.put("Legumes", "#8B4513");       // SaddleBrown
        categoryColorMap.put("Mushrooms", "#D2B48C");     // Tan
        categoryColorMap.put("Eggs", "#FFFFE0");          // LightYellow
        categoryColorMap.put("Poultry", "#CD5C5C");       // IndianRed
        categoryColorMap.put("Condiments", "#808080");    // Gray
        categoryColorMap.put("Oils", "#FFDAB9");          // PeachPuff
        categoryColorMap.put("Soups", "#BC8F8F");         // RosyBrown
        categoryColorMap.put("Salads", "#98FB98");        // PaleGreen
        categoryColorMap.put("Fermented Foods", "#A52A2A");// Brown
        categoryColorMap.put("Frozen Foods", "#00BFFF");  // DeepSkyBlue
        categoryColorMap.put("Pickles", "#9ACD32");       // YellowGreen
        categoryColorMap.put("Sauces", "#FFB6C1");        // LightPink
        categoryColorMap.put("Broths", "#B8860B");        // DarkGoldenRod

        var nameLabel = new JLabel("Category statistics:");
        nameLabel.setFont(new Font("Serif", Font.BOLD, 20));
        this.add(nameLabel, BorderLayout.NORTH);

        var categoryScrollPanel = createCategoryStatisticsScrollPanel(categoryColorMap);
        this.add(categoryScrollPanel, BorderLayout.CENTER);


    }

    private JScrollPane createCategoryStatisticsScrollPanel(Map<String, String> categoryColorMap) {
        // PLACEHOLDER FUNCTION
        var panel = new JPanel();
        panel.setMinimumSize(new Dimension(100, 100));
        panel.setLayout(new BoxLayout(panel, BoxLayout.PAGE_AXIS));

        int i = 0;
        for (String category : categoryColorMap.keySet()) {
            var recipeNoun = "";
            if (i == 0) {
                recipeNoun = "No Recipes";
            }
            else if (i == 1) {
                recipeNoun = "1 Recipe";
            }
            else {
                recipeNoun = String.format("%d Recipes", i);
            }
            var label = new JLabel(String.format("%s: %s (%.2f %%)", category, recipeNoun, ((float) (i)/465) * 100));
            i++;

            label.setOpaque(true);
            label.setFont(new Font("Serif", Font.PLAIN, 20));
            label.setBackground(Color.decode(categoryColorMap.get(category)));
            label.setForeground(utils.getGoodForegroundColor(Color.decode(categoryColorMap.get(category))));
            panel.add(label);
        }
        var scroll = new JScrollPane(panel, JScrollPane.VERTICAL_SCROLLBAR_ALWAYS, JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        scroll.getVerticalScrollBar().setUnitIncrement(5);
        return scroll;
    }
}
