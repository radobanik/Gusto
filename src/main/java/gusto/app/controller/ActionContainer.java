package gusto.app.controller;

import javax.swing.*;
import java.awt.event.ActionEvent;

/**
 * ActionContainer encapsulates own action which can be
 * dynamically changed.
 */
public class ActionContainer extends AbstractAction {
    private Action action = null;

    public ActionContainer(String name) {
        super(name);
    }

    public ActionContainer(String name, Icon icon) {
        super(name, icon);
    }

    public Action getAction() {
        return action;
    }

    public void setAction(Action action) {
        this.action = action;
    }

    private void invokeAction(ActionEvent event) {
        action.actionPerformed(event);
    }

    @Override
    public void actionPerformed(ActionEvent event) {
        if (action != null) {
            invokeAction(event);
        }
    }
}
