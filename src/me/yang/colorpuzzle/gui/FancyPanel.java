package me.yang.colorpuzzle.gui;

import javax.swing.*;
import java.awt.*;

public class FancyPanel extends JPanel {
    protected final MainPanel parent;

    public FancyPanel(MainPanel parent) {
        this.parent = parent;
    }

    @Override
    public void paint(Graphics g) {
        super.paint(g);
    }

    @Override
    protected void paintChildren(Graphics g) {
        super.paintChildren(g);
    }
}
