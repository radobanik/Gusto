package gusto.view.panels;

import gusto.model.ModelType;

import javax.swing.*;
import java.awt.*;

public class RecipePanel extends MainPanel {

    /**
     * Panel used in JTabbedPane of MainFrame.
     */
    public RecipePanel() {
        super(ModelType.RECIPE);

        var filterButton = new JButton("Filter recipes");
        filterButton.addActionListener(e -> {
            // Add JFrame call
            var filterDialog = new JDialog(null, "Filter", Dialog.ModalityType.APPLICATION_MODAL);
            filterDialog.setSize(200, 200);

            var saveButton = new JButton("Filter");
            saveButton.addActionListener(f -> {
                // Set filter properties to RecipePanel
                filterDialog.dispose();
            });
            filterDialog.add(saveButton);
            filterDialog.setVisible(true);
        });
        toolBar.add(filterButton);

        var cancelFilterButton = new JButton("Cancel Filter");
        cancelFilterButton.addActionListener(e -> {
            // Code to execute
        });
        toolBar.add(cancelFilterButton);
    }

}
