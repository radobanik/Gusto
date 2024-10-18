package gusto.view.panels;

import gusto.model.ModelType;

public class UnitPanel extends MainPanel {
    public UnitPanel() {
        super(ModelType.UNIT);

        // Edit should not be available to Units
        this.editAction.setEnabled(false);
    }
}
