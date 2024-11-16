package gusto.APP.view.dialogs;

import net.miginfocom.swing.MigLayout;

import javax.swing.*;
import java.awt.*;
import java.io.File;
import java.util.Objects;

public class ExportDialog extends EntityDialog {
    private final JPanel panel = new JPanel(new MigLayout());
    private final String NO_FILE_SELECTED = "<no file selected>";
    private final JLabel fileName = new JLabel(NO_FILE_SELECTED);
    private final JButton openFileChooser = new JButton("Select file");
    private final JFileChooser fileChooser = new JFileChooser();
    private final JCheckBox exportAssociatedOnly = new JCheckBox("Export only associated entities");
    private File file = null;

    public ExportDialog() {
        JPanel selectFilePanel = new JPanel(new MigLayout());
        selectFilePanel.add(new JLabel("Selected file:"), "grow");
        selectFilePanel.add(fileName, "w 200!, grow, wrap");
        selectFilePanel.add(openFileChooser, "grow");
        panel.add(selectFilePanel, "wrap");
        openFileChooser.addActionListener(e -> {
           int r = fileChooser.showOpenDialog(this.getMainPanel());
           if (r == JFileChooser.APPROVE_OPTION) {
               File selectedFile = fileChooser.getSelectedFile();
               if (!Objects.isNull(selectedFile)) {
                   file = selectedFile;
                   fileName.setText(selectedFile.getName());
               }
           }
        });

        fileChooser.setDialogTitle("Select file");
        fileChooser.setApproveButtonText("Open");

        panel.add(exportAssociatedOnly);
        add(panel);
    }

    public File getFile() {
        return file;
    }

    public boolean getExportAssociatedOnly() {
        return exportAssociatedOnly.isSelected();
    }
}
