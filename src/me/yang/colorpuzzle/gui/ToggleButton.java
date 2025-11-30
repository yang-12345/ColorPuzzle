package me.yang.colorpuzzle.gui;

import me.yang.colorpuzzle.util.PuzzleUtil;

import java.awt.*;

public class ToggleButton extends FancyButton {
    private static final Color COLOR = new Color(237, 237, 237);
    private boolean on = false;
    private double toggleAnimationProgress = 0.0D;

    public ToggleButton() {
        super(null, null);
        this.setSize(48, 26);
        this.addActionListener(e -> this.toggle());
    }

    @Override
    public void paint(Graphics g) {
        long l = System.nanoTime();
        this.toggleAnimationProgress = Math.clamp(this.toggleAnimationProgress
                + Math.max(0.4D, Math.sin(this.toggleAnimationProgress * Math.PI)) * (this.on ? 1.0D : -1.0D) * (l - this.lastRenderingTime) / 200000000.0D,
                0.0D, 1.0D);
        super.paint(g);
    }

    @Override
    protected void paintComponent(Graphics g) {
        int i = 4 + (int) (25.0D * this.toggleAnimationProgress);
        double d = PuzzleUtil.lerp(0.0D, -13.0D, this.getAnimationProgress());
        double e = 0.75D * d;
        g.setColor(new Color((int) (PuzzleUtil.lerp(208.0D, 96.0D, toggleAnimationProgress) + e),
                (int) (PuzzleUtil.lerp(88.0D, 192.0D, toggleAnimationProgress) + e),
                48 + (int) e));
        g.fillRoundRect(1, 3, this.getWidth() - 2, this.getHeight() - 6, 12, 12);
        g.setColor(new Color((int) PuzzleUtil.lerp(166.0D, 77.0D, toggleAnimationProgress),
                (int) PuzzleUtil.lerp(70.0D, 154.0D, toggleAnimationProgress),
                36));
        g.fillRoundRect(this.getWidth() / 2 - 1, 6, 3, 14, 4, 4);
        g.setColor(Color.LIGHT_GRAY);
        g.drawRoundRect(1, 3, this.getWidth() - 2, this.getHeight() - 6, 12, 12);
        //g.setColor(COLOR);
        int j = 237 + (int) d;
        g.setColor(new Color(j, j, j));
        g.fillRoundRect(i, 1, 15, this.getHeight() - 2, 6, 6);
        g.setColor(Color.LIGHT_GRAY);
        g.drawRoundRect(i, 1, 15, this.getHeight() - 2, 6, 6);
        g.setColor(Color.BLACK);
    }

    public boolean isOn() {
        return this.on;
    }

    public void toggle() {
        this.on = !this.on;
    }
}
