package gusto.app.view.panels;

import gusto.app.renderers.BaseRenderer;

import javax.swing.*;
import javax.swing.table.TableModel;
import java.awt.*;

/**
 * Base class for Tables in Tabs
 */
public class BasePanelTable extends JTable {

    public BasePanelTable(TableModel tableModel) {
        super();
        this.setModel(tableModel);
        this.setDefaultRenderer(String.class, new BaseRenderer<>(String.class));
        this.setDefaultRenderer(Integer.class, new BaseRenderer<>(Integer.class));
        this.setDefaultRenderer(Double.class, new BaseRenderer<>(Double.class));
        this.setAutoCreateRowSorter(true);

        this.getTableHeader().setResizingAllowed(false);
        this.getTableHeader().setReorderingAllowed(false);
        this.getTableHeader().setFont(new Font("Courier", Font.PLAIN, 12));

        this.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(200, 200, 200)));

        this.setGridColor(new Color(200, 200, 200));
        this.setShowHorizontalLines(true);
        this.setShowVerticalLines(true);
    }
}
