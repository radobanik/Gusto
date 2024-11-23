package gusto.app.actions;

import gusto.app.utils.Icons;
import gusto.app.view.panels.MainPanel;

import javax.swing.*;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;

public class RecipeDetailAction extends AbstractAction {

    private final JTable table;
    private final MainPanel mainPanel;

    public RecipeDetailAction(JTable table, MainPanel mainPanel) {
        super("Detail", Icons.RECIPE_DETAIL_ICON);
        this.table = table;
        this.mainPanel = mainPanel;

        putValue(SHORT_DESCRIPTION, "Add");
        putValue(MNEMONIC_KEY, KeyEvent.VK_A);
        putValue(ACCELERATOR_KEY, KeyStroke.getKeyStroke("ctrl N"));
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        int row = table.getSelectedRow();
        System.out.println(row);
    }
}
