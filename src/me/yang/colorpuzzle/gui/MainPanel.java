package me.yang.colorpuzzle.gui;

import me.yang.colorpuzzle.util.KeyPressedAction;
import me.yang.colorpuzzle.util.PuzzleUtil;

import javax.swing.*;
import javax.swing.text.JTextComponent;
import java.awt.*;
import java.awt.datatransfer.StringSelection;
import java.awt.event.ActionEvent;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.event.KeyEvent;

/**
 * The main panel which is directly contained in the main frame.
 */
public class MainPanel extends JLayeredPane {
    private final JFrame frame;
    private final FancyButton giveUpButton;
    private final FancyButton aboutButton;
    private final FancyButton settingsButton;
    private final FancyButton builderButton;
    private final FancyButton exportButton;
    private final HintLabel hintLabel = new HintLabel();
    private final GamePanel gamePanel;
    private final AboutPanel aboutPanel;
    private final SettingsPanel settingsPanel;
    private final BuilderPanel builderPanel;
    private JPanel prevPanel;
    private JPanel currentPanel;
    private double switchingAnimationProgress = 0.0D;
    private long lastRenderingTime = System.nanoTime();
    private double switchingPageCount = 0.0D;

    public MainPanel(JFrame frame) {
        this.setLayout(null);
        this.setBackground(new Color(255, 255, 255, 255));
        this.addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                MainPanel.this.onResize(MainPanel.this.getWidth(), MainPanel.this.getHeight());
            }
        });
        this.frame = frame;
        
        this.currentPanel = this.gamePanel = new GamePanel(this);
        this.gamePanel.setBounds(0, 35, this.getWidth(), this.getHeight() - 35);
        this.add(this.gamePanel);
        this.aboutPanel = new AboutPanel(this);
        this.aboutPanel.setBounds(0, 35, this.getWidth(), this.getHeight() - 40);
        this.aboutPanel.setVisible(false);
        this.add(this.aboutPanel);
        this.settingsPanel = new SettingsPanel(this);
        this.settingsPanel.setBounds(0, 35, this.getWidth(), this.getHeight() - 40);
        this.settingsPanel.setVisible(false);
        this.add(this.settingsPanel);
        this.builderPanel = new BuilderPanel(this);
        this.builderPanel.setBounds(0, 35, this.getWidth(), this.getHeight() - 40);
        this.builderPanel.setVisible(false);
        this.add(this.builderPanel);

        this.giveUpButton = new FancyButton("放弃");
        this.giveUpButton.setBounds(5, 5, 80, 28);
        this.giveUpButton.addActionListener(e -> {
            this.gamePanel.giveUp();
            this.returnToGamePanel();
        });
        this.add(this.giveUpButton);

        FancyButton resetButton = new FancyButton("重来");
        resetButton.setBounds(90, 5, 80, 28);
        resetButton.addActionListener(e -> {
            this.gamePanel.reset();
            this.returnToGamePanel();
        });
        this.add(resetButton);

        FancyButton newGameButton = new FancyButton("新游戏");
        newGameButton.setBounds(175, 5, 80, 28);
        newGameButton.addActionListener(e -> {
            this.getGameSettings().setValue("seed", 0L);
            this.getGameSettings().setValue("code", "");
            this.newGame();
            this.returnToGamePanel();
        });
        this.add(newGameButton);

        this.aboutButton = new FancyButton(PuzzleUtil.getIcon("/assets/about.png"));
        this.aboutButton.setBounds(300, 5, 28, 28);
        this.aboutButton.addActionListener(e -> this.switchPanel(
                this.currentPanel == this.aboutPanel ? this.gamePanel : this.aboutPanel));
        this.add(this.aboutButton);

        this.settingsButton = new FancyButton(PuzzleUtil.getIcon("/assets/settings.png"));
        this.settingsButton.setBounds(300, 5, 28, 28);
        this.settingsButton.addActionListener(e -> this.switchPanel(
                this.currentPanel == this.settingsPanel ? this.gamePanel : this.settingsPanel));
        this.add(this.settingsButton);

        this.builderButton = new FancyButton(PuzzleUtil.getIcon("/assets/builder.png"));
        this.builderButton.setBounds(300, 5, 28, 28);
        this.builderButton.addActionListener(e -> this.switchPanel(
                this.currentPanel == this.builderPanel ? this.gamePanel : this.builderPanel));
        this.add(this.builderButton);

        this.exportButton = new FancyButton(PuzzleUtil.getIcon("/assets/export.png"));
        this.exportButton.setBounds(300, 5, 28, 28);
        this.exportButton.addActionListener(e -> this.gamePanel.encodePuzzle().orElse(str -> {
            StringSelection stringSelection = new StringSelection(str);
            Toolkit.getDefaultToolkit().getSystemClipboard().setContents(stringSelection, null);
            this.setLiteralHint("导出成功：已复制谜题代码到剪贴板上");
        }, str -> this.setErrorHint("导出失败：" + str)));
        this.add(this.exportButton);

        this.hintLabel.setHint("start");
        this.hintLabel.setBounds(0, 400, 100, 28);
        this.hintLabel.setCenterX(300);
        this.add(this.hintLabel);
        this.setLayer(this.hintLabel, 10);

        this.registerKeyBindings();

        GameSettings gameSettings = this.getGameSettings();
        this.gamePanel.newGame(gameSettings.getInteger("vertices_count"),
                gameSettings.getDouble("edges_density"),
                gameSettings.getBoolean("reflexivity"));
    }



    // You can use Number Key 1-9 to select vertices
    private void registerKeyBindings() {
        for (int i = 1; i < 9; i++) {
            String str = Integer.toString(i);
            this.putKeyBinding(KeyStroke.getKeyStroke(str), "select_vertex_" + str,
                    KeyPressedAction.of(() -> this.gamePanel.select(str, true)));
        }
        this.putKeyBinding(KeyStroke.getKeyStroke(KeyEvent.VK_Q, 0), "give_up",
                KeyPressedAction.of(this.gamePanel::giveUp));
        this.putKeyBinding(KeyStroke.getKeyStroke(KeyEvent.VK_Q, KeyEvent.SHIFT_DOWN_MASK), "give_up_failed",
                KeyPressedAction.of(this.gamePanel::giveUpFailed));
        this.putKeyBinding(KeyStroke.getKeyStroke("R"), "reset", KeyPressedAction.of(this.gamePanel::reset));
        this.putKeyBinding(KeyStroke.getKeyStroke("T"), "new_game", KeyPressedAction.of(this::newGame));
    }

    private void putKeyBinding(KeyStroke keyStroke, String mapKey, Action action) {
        this.getInputMap(WHEN_IN_FOCUSED_WINDOW).put(keyStroke, mapKey);
        this.getActionMap().put(mapKey, new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (MainPanel.this.canHandleGameKeyboardInput()) {
                    action.actionPerformed(e);
                }
            }
        });
    }

    private void onResize(int width, int height) {
        PuzzleUtil.setPosition(this.aboutButton, width - 35, 5);
        PuzzleUtil.setPosition(this.settingsButton, width - 68, 5);
        PuzzleUtil.setPosition(this.builderButton, width - 101, 5);
        PuzzleUtil.setPosition(this.exportButton, width - 134, 5);
        PuzzleUtil.setPosition(this.hintLabel, 0, height - 49);
        this.hintLabel.setCenterX(width / 2);

        this.gamePanel.setBounds(0, 40, width, height - 40);
        this.gamePanel.onResize(width, height - 40);
        this.aboutPanel.setBounds(0, 40, width, height - 40);
        this.settingsPanel.setBounds(0, 40, width, height - 40);
        this.settingsPanel.onResize(width, height - 40);
        this.builderPanel.setBounds(0, 40, width, height - 40);
    }

    public void setRandomHint(String hintType) {
        this.setRandomHint(hintType, PuzzleUtil.TEXT_COLOR);
    }

    public void setRandomHint(String hintType, Color color) {
        this.hintLabel.setForeground(color);
        this.hintLabel.setHint(hintType);
    }

    public void setLiteralHint(String text) {
        this.setLiteralHint(text, PuzzleUtil.TEXT_COLOR);
    }

    public void setLiteralHint(String text, Color color) {
        this.hintLabel.setForeground(color);
        this.hintLabel.setText(text);
    }

    public void setErrorHint(String text) {
        this.setLiteralHint(text, Color.RED);
        this.vibrateHint();
    }

    public void vibrateHint() {
        this.hintLabel.vibrate();
    }

    @Override
    public void paintComponent(Graphics g) {
        ((Graphics2D) g).setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        this.paintBackground(g);
        long nanoTime = System.nanoTime();
        long l = nanoTime - this.gamePanel.lastGiveUpFailedTime;
        if (l < 500000000L) {
            PuzzleUtil.setPosition(this.giveUpButton, 5.5D + 2.5D * Math.sin(l),
                    5.5D + 2.5D * Math.sin(1.414D * l));
        } else {
            PuzzleUtil.setPosition(this.giveUpButton, 5, 5);
        }

        this.switchingAnimationProgress = PuzzleUtil.clamp(this.switchingAnimationProgress
                + (nanoTime - this.lastRenderingTime) / 500000000.0D, 0.0D, 1.0D);
        if (this.prevPanel != null && this.prevPanel.isVisible()) {
            double d = 1.2D * this.getWidth() * (1.0D - PuzzleUtil.cube(1.0D - this.switchingAnimationProgress));
            PuzzleUtil.setPosition(this.prevPanel, d, 40);
            PuzzleUtil.setPosition(this.currentPanel, -1.2D * this.getWidth() + d, 40);
            if (this.prevPanel != this.aboutPanel && this.currentPanel == this.aboutPanel) {
                this.hintLabel.setCenterX((int) (0.5D * this.getWidth() + d));
            } else if (this.prevPanel == this.aboutPanel && this.currentPanel != this.aboutPanel) {
                this.hintLabel.setCenterX((int) (-0.7D * this.getWidth() + d));
            } else {
                this.hintLabel.setCenterX(this.getWidth() / 2);
            }
            if (this.switchingAnimationProgress == 1.0D) {
                this.prevPanel.setVisible(false);
            }
        }
        if (this.switchingPageCount > 10.0D) {
            this.setRandomHint("switch_page_too_fast");
            this.switchingPageCount = 0.0D;
        } else {
            this.switchingPageCount = Math.max(0.0D,
                    this.switchingPageCount - (nanoTime - this.lastRenderingTime) / 400000000.0D);
        }
        this.lastRenderingTime = nanoTime;

        super.paintComponent(g);
    }

    private void paintBackground(Graphics g) {
        g.setColor(Color.WHITE);
        g.fillRect(0, 0, this.getWidth(), this.getHeight());
        Graphics2D g2d = (Graphics2D) g;
        Paint paint = g2d.getPaint();
        GradientPaint gradientPaint1 = new GradientPaint(10, 0, Color.WHITE,
                200, 0, Color.LIGHT_GRAY);
        GradientPaint gradientPaint2 = new GradientPaint(this.getWidth() - 210, 0, Color.LIGHT_GRAY,
                this.getWidth() - 5, 0, Color.WHITE);
        g2d.setPaint(gradientPaint1);
        g.fillRect(0, 39, this.getWidth() / 2, 1);
        g2d.setPaint(gradientPaint2);
        g.fillRect(this.getWidth() / 2, 39, this.getWidth() / 2, 1);
        g2d.setPaint(paint);
        g.setColor(Color.BLACK);
    }
    
    public void switchPanel(JPanel panel) {
        if (this.currentPanel == panel) {
            return;
        }
        if (this.prevPanel != null) {
            this.prevPanel.setVisible(false);
        }
        this.prevPanel = this.currentPanel;
        this.switchingAnimationProgress = 0.0D;
        this.currentPanel = panel;
        this.currentPanel.setVisible(true);
        this.switchingPageCount++;
    }

    public void returnToGamePanel() {
        this.switchPanel(this.gamePanel);
    }

    public void newGame() {
        GameSettings gameSettings = this.getGameSettings();
        String str = gameSettings.getValue("code", String.class);
        if (!str.isEmpty()) {
            this.gamePanel.newGame(str);
        } else {
            long l = gameSettings.getLong("seed");
            if (l == 0) {
                this.gamePanel.newGame(gameSettings.getInteger("vertices_count"),
                        gameSettings.getDouble("edges_density"),
                        gameSettings.getBoolean("reflexivity"));
            } else {
                this.gamePanel.newGame(gameSettings.getInteger("vertices_count"),
                        gameSettings.getDouble("edges_density"),
                        gameSettings.getBoolean("reflexivity"),
                        gameSettings.getLong("seed"));
            }
        }
    }

    public GameSettings getGameSettings() {
        return this.settingsPanel.getGameSettings();
    }

    public void onUpdateGameSettings() {
        this.gamePanel.onUpdateGameSettings();
    }
    
    private boolean canHandleGameKeyboardInput() {
        return !(this.frame.getFocusOwner() instanceof JTextComponent) && this.currentPanel == this.gamePanel;
    }
}
