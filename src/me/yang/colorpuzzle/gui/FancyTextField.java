package me.yang.colorpuzzle.gui;

import me.yang.colorpuzzle.util.PuzzleUtil;

import javax.swing.*;
import java.awt.*;

/**
 * A text field with more beautiful looks.
 */
public class FancyTextField extends JTextField {
    private double animationProgress;
    private long lastRenderingTime = System.nanoTime();

    public FancyTextField(String text) {
        super(text);
        this.setBorder(null);
        this.setFont(PuzzleUtil.TEXT_FONT);
        this.setForeground(PuzzleUtil.TEXT_COLOR);
    }

    @Override
    protected void paintComponent(Graphics g) {
        g.translate(0, 5);
        super.paintComponent(g);
        g.translate(0, -5);
        long l = System.nanoTime();
        this.animationProgress = PuzzleUtil.clamp(this.animationProgress
                        + (this.hasFocus() ? Math.max(0.01D, 1.0D - PuzzleUtil.square(this.animationProgress))
                        : -Math.max(0.01D, 3.0D - 3.0D * PuzzleUtil.square(1.0D - this.animationProgress)))
                        * (l - this.lastRenderingTime) / 500000000.0D,
                0.0D, 1.0D);
        this.lastRenderingTime = l;
        g.setColor(Color.LIGHT_GRAY);
        g.fillRect(0, this.getHeight() - 1, this.getWidth(), 1);
        g.setColor(new Color(10, 133, 217));
        double d = this.getWidth() / 2.0D;
        double e = PuzzleUtil.lerp(d, 0.0D, PuzzleUtil.cube(1.0D - this.animationProgress));
        g.fillRect((int) (d - e), this.getHeight() - 2, (int) (2.0D * e), 2);
    }
}
