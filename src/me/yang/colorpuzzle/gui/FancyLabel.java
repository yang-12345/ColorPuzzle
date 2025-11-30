package me.yang.colorpuzzle.gui;

import me.yang.colorpuzzle.util.PuzzleUtil;

import javax.swing.*;

/**
 * A label with more beautiful looks.
 */
public class FancyLabel extends JLabel {
    public FancyLabel(String text) {
        super(text);
        this.setFont(PuzzleUtil.TEXT_FONT);
        this.setForeground(PuzzleUtil.TEXT_COLOR);
    }
}
