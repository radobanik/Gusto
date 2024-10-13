package gusto.view;

import javax.swing.*;

public class MainWindow {
    /**
     * Main window of CookBook app.
     */
    public final MainJFrame frame;

    /* Place for Actions */

    public MainWindow() {
        frame = createMainFrame();
        frame.pack();
    }

    private MainJFrame createMainFrame() {
        var frame = new MainJFrame();
        frame.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        return frame;
    }

    public void show() {
        frame.setVisible(true);
    }
}
