package gusto.APP.view.panels;

import gusto.APP.renderers.BaseRenderer;
import gusto.APP.renderers.PercentageRenderer;

import javax.swing.*;
import javax.swing.table.TableModel;

public class BasePanelTable extends JTable {

    public BasePanelTable(TableModel dm) {
        super(dm);
        this.setDefaultRenderer(String.class, new BaseRenderer<String>());
        this.setDefaultRenderer(Integer.class, new BaseRenderer<Integer>());
        this.setAutoCreateRowSorter(true);
        this.getTableHeader().setResizingAllowed(false);
        this.getTableHeader().setReorderingAllowed(false);
    }
}
