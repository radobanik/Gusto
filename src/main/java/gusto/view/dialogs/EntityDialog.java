package gusto.view.dialogs;

import net.miginfocom.swing.MigLayout;

import javax.swing.*;
import java.awt.*;

import static javax.swing.JOptionPane.*;

public class EntityDialog {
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
