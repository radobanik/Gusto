package gusto.view.dialogs;

import net.miginfocom.swing.MigLayout;
import javax.swing.*;
import java.awt.*;

public class RecipeDialog extends JDialog {
    private final JPanel panel = new JPanel();
    private final JTextField recipeName = new JTextField();
    private final JTable ingredients = new JTable();

    public RecipeDialog() {
        setSize(500, 500);
        setLayout(new MigLayout("wrap 1"));
        panel.setLayout(new MigLayout());

        panel.add(new JLabel("Recipe name:"));
        recipeName.setEditable(false);
        panel.add(recipeName, "grow, wmin 250lp, wrap");

        panel.add(new JLabel("Ingredients:"));

        add(panel);
    }
}
