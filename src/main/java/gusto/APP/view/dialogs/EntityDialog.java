package gusto.APP.view.dialogs;

import net.miginfocom.swing.MigLayout;

import javax.swing.*;
import java.awt.*;

public class EntityDialog {
    public EntityDialog() {
        mainPanel.requestFocusInWindow();
    }
    private final JPanel mainPanel = new JPanel(new MigLayout("wrap 1"));

    public void add(JComponent component) {
        mainPanel.add(component);
    }

    public void setSize(Dimension d) {
        mainPanel.setSize(d);
    }

    public JPanel getMainPanel() {
        return mainPanel;
    }
}
