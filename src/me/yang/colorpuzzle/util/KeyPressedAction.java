package me.yang.colorpuzzle.util;

import javax.swing.*;
import java.awt.event.ActionEvent;
import java.util.function.Consumer;

/**
 * Used for key bindings.
 */
public class KeyPressedAction extends AbstractAction {
    private final Consumer<ActionEvent> action;

    private KeyPressedAction(Consumer<ActionEvent> action) {
        this.action = action;
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        this.action.accept(e);
    }

    public static KeyPressedAction of(Consumer<ActionEvent> action) {
        return new KeyPressedAction(action);
    }

    public static KeyPressedAction of(Runnable action) {
        return of(e -> action.run());
    }
}
