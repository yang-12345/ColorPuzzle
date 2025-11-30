package me.yang.colorpuzzle.gui;

import me.yang.colorpuzzle.util.PuzzleUtil;
import me.yang.colorpuzzle.util.math.Vec2f;
import me.yang.colorpuzzle.util.math.ColoredVertex;

import java.awt.*;

/**
 * A button, which is also an implementation of {@code ColoredVertex}. It can
 * be selected, which inverts all the {@code DotComponent} instances which are
 * connected to it through a {@code Graph}.
 */
public class VertexComponent extends FancyButton implements ColoredVertex {
    private final String name;
    private Vec2f position;
    private boolean selected = false;
    private boolean inverted = false;
    private long highlightTime = System.nanoTime() - 1000000000L;

    public VertexComponent(String name, Vec2f position) {
        super("");
        this.name = name;
        this.position = position;
        setSize(30, 30);
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public Vec2f getPosition() {
        return position;
    }

    @Override
    public boolean isInverted() {
        return inverted;
    }

    @Override
    public void invert() {
        inverted = !inverted;
    }

    public void setPosition(Vec2f position) {
        this.position = position;
    }

    public void selectVertex() {
        selected = !selected;
    }

    public boolean isVertexSelected() {
        return selected;
    }

    public void highlight() {
        highlightTime = System.nanoTime();
    }

    public long getHighlightTime() {
        return highlightTime;
    }

    public void onPanelResized(int width, int height) {
        PuzzleUtil.setPosition(this, 50 + (int) (position.x() * (width - 100)), 15 + (int) (position.y() * (height - 100)));
    }

    @Override
    public void paintComponent(Graphics g) {
        if (selected) {
            g.setColor(Color.GREEN.darker().darker());
            g.drawOval(8, 8, 14, 14);
        }
        g.setColor(inverted ? Color.DARK_GRAY : Color.WHITE);
        g.fillOval(11, 11, 8, 8);
        g.setColor(Color.BLACK);
        g.drawOval(11, 11, 8, 8);
        g.setColor(PuzzleUtil.TEXT_COLOR);
        g.setFont(PuzzleUtil.TEXT_FONT);
        g.drawString(getName(), 5, 30);
        g.setColor(Color.BLACK);
    }
}
