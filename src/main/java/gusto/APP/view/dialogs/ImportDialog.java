package gusto.APP.view.dialogs;

import net.miginfocom.swing.MigLayout;

import javax.swing.*;
import java.io.File;

public class ImportDialog extends EntityDialog {
    private final JPanel panel = new JPanel(new MigLayout());
    private final JFileChooser fileChooser = new JFileChooser();
    private final JRadioButton overwrite = new JRadioButton("Overwrite conflicting entities");
    private final JRadioButton ignore = new JRadioButton("Skip conflicting entities");

    public ImportDialog() {
        panel.add(new JLabel("Select file: *"), "grow, wrap");
        panel.add(fileChooser, "grow, wrap");

        panel.add(overwrite, "grow, wrap");
        panel.add(ignore, "grow, wrap");

        add(panel);

        ButtonGroup bg = new ButtonGroup();
        bg.add(overwrite);
        bg.add(ignore);
        overwrite.setSelected(true);
    }

    public File getFile() {
        return fileChooser.getSelectedFile();
    }

    public boolean overwrite() {
        return overwrite.isSelected();
    }
}
