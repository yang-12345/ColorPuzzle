package me.yang.colorpuzzle.gui;

import me.yang.colorpuzzle.util.PuzzleUtil;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

/**
 * The panel of 'About' page with fancy animation effects.
 */
public class AboutPanel extends FancyPanel {
    private int mainTextsIndex;
    private long lastOpenTime;
    private final List<FancyLabel> labels;

    public AboutPanel(MainPanel parent) {
        super(parent);
        this.setLayout(null);
        this.setBackground(Color.WHITE);
        this.labels = new ArrayList<>();
        FancyLabel title = new FancyLabel("关于这款游戏 - Color Puzzle");
        title.setFont(title.getFont().deriveFont(30.0F));
        title.setBounds(30, 10, 500, 40);
        this.add(title);
        this.labels.add(title);
        this.addText("Color Puzzle v0.0.1，反色谜题。");
        this.addText("Created by yang_12345 (a.k.a. RikkaKawaii0612).");
        this.addText("有趣的益智小游戏。");
        this.addText("动画使用高级Java Swing渲染技术。");
        this.addText("游戏图标是从 Bilibili@小鸟游诗柳 的头像截取的。");
        this.addText("另外这动画效果是真帅吧。");
        this.addText("没了。");
        this.addText("");
        this.addText("");
        this.addText("");
        this.addText("- 邪王真眼は最高です！", Color.LIGHT_GRAY);
        this.addText("- 爆ぜろリアル！弾けろシナプス！Vanishment This World！", Color.LIGHT_GRAY);
    }

    private void addText(String text) {
        this.addText(text, PuzzleUtil.TEXT_COLOR);
    }

    private void addText(String text, Color color) {
        FancyLabel label = new FancyLabel(text);
        label.setBounds(30, 65 + 26 * this.mainTextsIndex, 500, 26);
        label.setFont(label.getFont().deriveFont(Font.PLAIN, 14.0F));
        label.setForeground(color);
        this.add(label);
        this.labels.add(label);
        this.mainTextsIndex++;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        long l = System.nanoTime() - this.lastOpenTime;
        for (int i = 0; i < this.labels.size(); i++) {
            FancyLabel label = this.labels.get(i);
            double d = PuzzleUtil.clamp(0.2D - 0.75D * i + l / 1500000000.0D, 0.0D, 1.0D);
            label.setBounds((int) Math.ceil(PuzzleUtil.lerp(-10.0D, 30.0D, 0.5D - 0.5D * Math.cos(Math.PI * d))), label.getY(), label.getWidth(), label.getHeight());
            int j = (int) Math.min(255.0D, 280.0D * d * d * d);
            Color color = label.getForeground();
            label.setForeground(new Color(color.getRed(), color.getGreen(), color.getBlue(), j));
        }
    }

    @Override
    public void setVisible(boolean visible) {
        super.setVisible(visible);
        if (visible) {
            this.lastOpenTime = System.nanoTime();
        }
    }
}
