package gusto.app.model;

import javax.swing.*;
import java.awt.*;

public class BoundedList extends JList {
    @Override
    public int locationToIndex(Point location) {
        int index = super.locationToIndex(location);
        if (index != -1 && !getCellBounds(index, index).contains(location)) {
            return -1;
        }
        else {
            return index;
        }
    }
}
