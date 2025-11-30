package me.yang.colorpuzzle;

import me.yang.colorpuzzle.gui.MainPanel;
import me.yang.colorpuzzle.util.PuzzleUtil;

import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.io.IOException;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

public class Main {
    public static void main(String[] args) {
        JFrame frame = new JFrame("Color Puzzle");
        frame.setBounds(200, 200, 800, 600);
        MainPanel panel = new MainPanel(frame);
        frame.add(panel);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        PuzzleUtil.getPath("/assets/icon.png").ifPresent(url -> {
            try {
                Image icon = ImageIO.read(url);
                frame.setIconImage(icon);
            } catch (IOException e) {
                panel.setErrorHint("Failed to set icon: " + e.getMessage());
            }
        });
        frame.setVisible(true);
        Executors.newScheduledThreadPool(1).scheduleAtFixedRate(panel::repaint, 0, 16, TimeUnit.MILLISECONDS);
    }
}