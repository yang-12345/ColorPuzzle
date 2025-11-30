package me.yang.colorpuzzle.gui;

import me.yang.colorpuzzle.util.PuzzleUtil;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/**
 * A button with more beautiful looks.
 */
public class FancyButton extends JButton {
    private boolean hovered;
    private double animationProgress;
    protected long lastRenderingTime = System.nanoTime();

    public FancyButton(String text) {
        this(text, null);
    }

    public FancyButton(Icon icon) {
        this(null, icon);
    }

    public FancyButton(String text, Icon icon) {
        super(text, icon);
        this.setContentAreaFilled(false);
        this.setBorderPainted(false);
        this.setFocusPainted(false);
        this.setFont(PuzzleUtil.TEXT_FONT);
        this.setForeground(PuzzleUtil.TEXT_COLOR);
        this.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                if (!hovered) {
                    hovered = true;
                }
            }

            @Override
            public void mouseExited(MouseEvent e) {
                if (hovered) {
                    hovered = false;
                }
            }
        });
    }

    @Override
    public void paint(Graphics g) {
        long l = System.nanoTime();
        this.animationProgress = PuzzleUtil.clamp(this.animationProgress
                        + (this.hovered ? 1.0D : -1.0D) * (l - this.lastRenderingTime) / 200000000.0D,
                0.0D, 1.0D);
        this.lastRenderingTime = l;
        super.paint(g);
    }

    @Override
    protected void paintComponent(Graphics g) {
        int i = (int) PuzzleUtil.lerp(237, 224, this.getAnimationProgress());
        g.setColor(new Color(i, i, i));
        g.fillRoundRect(1, 1, this.getWidth() - 2, this.getHeight() - 2, 10, 10);
        g.setColor(Color.LIGHT_GRAY);
        g.drawRoundRect(1, 1, this.getWidth() - 2, this.getHeight() - 2, 10, 10);
        g.setColor(Color.BLACK);
        super.paintComponent(g);
    }

    public boolean isHovered() {
        return this.hovered;
    }

    public double getAnimationProgress() {
        return this.animationProgress;
    }
}
