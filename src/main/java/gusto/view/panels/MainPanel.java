package gusto.view.panels;

import gusto.actions.AddAction;
import gusto.actions.DeleteAction;
import gusto.model.ModelType;

import javax.print.StreamPrintService;
import javax.swing.*;
import javax.swing.border.Border;
import java.awt.*;

public class MainPanel extends JPanel {
    /**
     * Main Panel of TabbedPane.
     */
    public Action addAction;
//    public Action editAction;
    public Action deleteAction;

    public MainPanel(ModelType modelType) {
        this.addAction = new AddAction(null, modelType);
//        this.editAction = new EditAction(modelType);
        this.deleteAction = new DeleteAction(null, modelType);

        this.setLayout(new SpringLayout());

        var toolbar = createToolbar();
        var searchbar = createSearchbar();
        this.add(toolbar);
        this.add(searchbar);

        SpringLayout sl = (SpringLayout) this.getLayout();
        sl.putConstraint(SpringLayout.WEST, toolbar, 10, SpringLayout.WEST, this);
        sl.putConstraint(SpringLayout.EAST, searchbar, 10, SpringLayout.EAST, this);
    }

    private JToolBar createToolbar() {
        var toolbar = new JToolBar();
        toolbar.add(addAction);
//        toolbar.add(editAction);
        toolbar.add(deleteAction);
        return toolbar;
    }

    private JToolBar createSearchbar() {
        var searchbar = new JToolBar();
        searchbar.add(new JTextField(20));
        searchbar.add(new JButton("Search"));
        return searchbar;
    }
}
