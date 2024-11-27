package gusto.app.view.dialogs;

import gusto.app.model.ImportMode;
import gusto.app.utils.utils;
import net.miginfocom.swing.MigLayout;

import javax.swing.*;
import java.io.File;
import java.util.Objects;

public class ImportDialog extends EntityDialog {
    private final JPanel panel = new JPanel(new MigLayout());
    private final String NO_FILE_SELECTED = "<no file selected>";
    private final JLabel fileName = new JLabel(NO_FILE_SELECTED);
    private final JButton openFileChooser = new JButton("Select file");
    private final JFileChooser fileChooser = new JFileChooser();
    private final JRadioButton overwrite = new JRadioButton("Overwrite conflicting entities");
    private final JRadioButton skip = new JRadioButton("Skip conflicting entities");
    private final JRadioButton abort = new JRadioButton("Abort entire import on any conflict");
    private File file = null;

    public ImportDialog() {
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
        fileChooser.setAcceptAllFileFilterUsed(false);
        fileChooser.setFileFilter(utils.createFileFilter(".json"));

        panel.add(overwrite, "grow, wrap");
        panel.add(skip, "grow, wrap");
        panel.add(abort, "grow, wrap");
        add(panel);

        ButtonGroup bg = new ButtonGroup();
        bg.add(overwrite);
        bg.add(skip);
        bg.add(abort);
        overwrite.setSelected(true);
    }

    public File getFile() {
        return file;
    }

    public ImportMode getImportMode() {
        if (overwrite.isSelected()) {
            return ImportMode.OVERWRITE;
        } else if (skip.isSelected()) {
            return ImportMode.SKIP;
        }

        return ImportMode.ABORT;
    }
}
