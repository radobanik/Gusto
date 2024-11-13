package gusto.APP.view.dialogs;

import net.miginfocom.swing.MigLayout;

import javax.swing.*;
import java.io.File;

public class ExportDialog extends EntityDialog {
    private final JPanel panel = new JPanel(new MigLayout());
    private final JFileChooser fileChooser = new JFileChooser();
    private final JCheckBox exportAssociatedOnly = new JCheckBox("Export only associated entities");

    public ExportDialog() {
        panel.add(new JLabel("Select file: *"), "grow, wrap");
        panel.add(fileChooser, "grow, wrap");

        panel.add(exportAssociatedOnly);

        add(panel);
    }

    public File getFile() {
        System.out.println(fileChooser.getSelectedFile() != null ? fileChooser.getSelectedFile().getAbsolutePath() : null);
        return fileChooser.getSelectedFile();
    }

    public boolean getExportAssociatedOnly() {
        return exportAssociatedOnly.isSelected();
    }
}
