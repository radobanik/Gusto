package gusto.view.panels;

import javax.swing.*;
import java.awt.*;
import java.util.Arrays;
import java.util.List;

public class StatisticsPanel extends JPanel {
    public StatisticsPanel() {
        this.setLayout(new BorderLayout());

        List<String> categories = Arrays.asList(
                "Fruits", "Vegetables", "Dairy", "Meat", "Grains",
                "Seafood", "Nuts", "Seeds", "Beverages", "Snacks",
                "Sweets", "Spices", "Herbs", "Baked Goods", "Pasta",
                "Rice", "Cereals", "Legumes", "Mushrooms", "Eggs",
                "Poultry", "Condiments", "Oils", "Soups", "Salads",
                "Fermented Foods", "Frozen Foods", "Pickles", "Sauces", "Broths"
        );
        this.add(createCategoryStatisticsScrollPanel(categories));
    }

    private JScrollPane createCategoryStatisticsScrollPanel(List<String> categories) {
        // PLACEHOLDER FUNCTION
        var panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setPreferredSize(new Dimension(100, 100));

        for (int i = 0; i < categories.size(); i++) {
            var label = new JLabel(String.format("%s: %d (%.2f %%)", categories.get(i), i + 1, ((float) (i+1)/465) * 100));
            panel.add(label);
        }
        panel.setPreferredSize(new Dimension(40, 40));
        return new JScrollPane(panel);
    }
}
