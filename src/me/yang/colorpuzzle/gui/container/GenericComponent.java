package me.yang.colorpuzzle.gui.container;

import javax.swing.*;
import java.awt.*;

public interface GenericComponent {
    void render(Graphics2D g);

    void addTo(JComponent component);
}
