package me.yang.colorpuzzle.gui.container;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class GenericContainer implements GenericComponent {
    private final List<GenericComponent> children;

    public GenericContainer() {
        this.children = new ArrayList<>();
    }

    public void add(GenericComponent component) {
        if (component == this) {
            throw new IllegalArgumentException("Cannot add GenericContainer to itself");
        }
        this.children.add(component);
    }

    public void add(JComponent component) {
        this.children.add(new SwingComponent(component));
    }

    @Override
    public void render(Graphics2D g) {
        this.children.forEach(genericComponent -> genericComponent.render(g));
    }

    @Override
    public void addTo(JComponent component) {
        this.children.forEach(genericComponent -> genericComponent.addTo(component));
    }
}
