package me.yang.colorpuzzle.gui.container;

import javax.swing.*;
import java.awt.*;

public record SwingComponent(JComponent component) implements GenericComponent {
    @Override
    public void render(Graphics2D g) {
        this.component.paint(g);
    }

    @Override
    public void addTo(JComponent component) {
        component.add(this.component);
    }
}
