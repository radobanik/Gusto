package gusto.view.panels;

import gusto.model.ModelType;

import javax.swing.*;

public class RecipePanel extends MainPanel {

    /**
     * Panel used in JTabbedPane of MainFrame.
     */
    public RecipePanel() {
        super(ModelType.RECIPE);

        var filterButton = new JButton("Filter recipes");
        filterButton.addActionListener(e -> {
            // Add JFrame call
            var filterFrame = new JFrame();
            filterFrame.setSize(200, 200);

            var saveButton = new JButton("Filter");
            saveButton.addActionListener(f -> {
                // Set filter properties to RecipePanel
                filterFrame.dispose();
            });
            filterFrame.add(saveButton);
            filterFrame.setVisible(true);
        });
        toolBar.add(filterButton);

        var cancelFilterButton = new JButton("Cancel Filter");
        cancelFilterButton.addActionListener(e -> {
            // Code to execute
        });
        toolBar.add(cancelFilterButton);
    }

}
