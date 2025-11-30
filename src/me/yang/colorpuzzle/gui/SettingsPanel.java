package me.yang.colorpuzzle.gui;

import me.yang.colorpuzzle.util.DataResult;
import me.yang.colorpuzzle.util.PuzzleUtil;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

/**
 * I believe you can get the usage through its name.
 */
public class SettingsPanel extends FancyPanel {
    private final List<SettingsEntry> settingsEntries;
    private final GameSettings gameSettings;

    public SettingsPanel(MainPanel parent) {
        super(parent);
        this.setLayout(null);
        this.setBackground(Color.WHITE);
        this.settingsEntries = new ArrayList<>();
        this.gameSettings = new GameSettings();
        this.addSettingsEntries();
        FancyButton performButton = new FancyButton("应用更改并开启新游戏");
        performButton.setBounds(28, 20, 160, 28);
        performButton.addActionListener(e -> {
            for (SettingsEntry entry : this.settingsEntries) {
                DataResult<?> result = entry.putContent(this.gameSettings);
                if (!result.isSuccess()) {
                    result.ifAbsent(err -> this.parent.setErrorHint("设置更改失败：" + err));
                    return;
                }
            }
            this.parent.newGame();
            this.parent.onUpdateGameSettings();
            this.parent.setLiteralHint("已更改游戏设置并开启新游戏");
            this.parent.returnToGamePanel();
        });
        this.add(performButton);
    }

    private void addSettingsEntries() {
        this.addStringEntry("谜题代码(Builder模式)", "使用创建好的代码来生成谜题。这会覆盖其它生成设置。留空则不使用",
                "code", s -> {
                    String str = s.trim();
                    if (str.isEmpty()) {
                        return DataResult.success(str);
                    }
                    DataResult<?> dataResult = PuzzleUtil.decodePuzzle(str);
                    return dataResult.map(str);
                }, "");
        this.addStringEntry("谜题种子", "同一份种子生成同一份图，留空或填写0以生成随机种子", "seed", s -> {
            try {
                return DataResult.success(s.isEmpty() ? 0L : Long.parseLong(s));
            } catch (NumberFormatException e) {
                return DataResult.success((long) s.hashCode());
            }
        }, "");
        this.addStringEntry("顶点数量", "控制顶点的数量", "vertices_count", s -> {
            try {
                int i = Integer.parseInt(s);
                if (i < 0) {
                    return DataResult.fail("顶点数量不能为负");
                } else if (i > 127) {
                    return DataResult.fail("大于等于128的顶点数量你是想要CPU烧烤吗？");
                }
                return DataResult.success(i);
            } catch (NumberFormatException e) {
                return DataResult.fail("顶点数量必须为数字");
            }
        }, "7");
        this.addStringEntry("边的密度", "控制不同两点间有一条边相连的概率", "edges_density", s -> {
            try {
                double d = Double.parseDouble(s);
                if (d < 0.0D || d > 1.0D) {
                    return DataResult.fail("边的密度必须在[0.0,1.0]之间");
                }
                return DataResult.success(d);
            } catch (NumberFormatException e) {
                return DataResult.fail("边的密度必须为数字");
            }
        }, "0.3");
        this.addBooleanEntry("自反图(false/true)", "决定顶点是否与自己相连。若为false，则谜题可能无解", "reflexivity", true);
    }

    private void addStringEntry(String name,
                                String description,
                                String associatedKey,
                                Function<String, DataResult<?>> contentConverter,
                                String defaultContent) {
        this.addEntry(new StringSettingsEntry(name, description, associatedKey, contentConverter, defaultContent));
    }

    private void addBooleanEntry(String name,
                                 String description,
                                 String associatedKey,
                                 boolean defaultValue) {
        this.addEntry(new BooleanSettingsEntry(name, description, associatedKey, defaultValue));
    }

    private void addEntry(SettingsEntry entry) {
        entry.setBounds(0, 70 + 60 * this.settingsEntries.size(), 100, 70);
        this.settingsEntries.add(entry);
        this.add(entry);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        g.setColor(Color.LIGHT_GRAY);
        g.drawLine(25, 69, this.getWidth() - 25, 69);
    }

    public GameSettings getGameSettings() {
        return this.gameSettings;
    }

    public void onResize(int width, int height) {
        this.settingsEntries.forEach(entry -> entry.onResize(width, height));
    }

    abstract static class SettingsEntry extends JPanel {
        protected final String associatedKey;

        SettingsEntry(String name, String description, String associatedKey) {
            this.associatedKey = associatedKey;
            this.setLayout(null);
            this.setBackground(Color.WHITE);
            FancyLabel nameLabel = new FancyLabel(name);
            nameLabel.setBounds(30, 6, 400, 28);
            this.add(nameLabel);
            FancyLabel descriptionLabel = new FancyLabel(description);
            descriptionLabel.setBounds(30, 26, 400, 28);
            descriptionLabel.setForeground(new Color(160, 160, 160));
            this.add(descriptionLabel);
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            g.setColor(Color.LIGHT_GRAY);
            g.drawLine(25, this.getHeight() - 1, this.getWidth() - 25, this.getHeight() - 1);
        }

        abstract DataResult<?> putContent(GameSettings gameSettings);

        abstract void onResize(int width, int height);
    }

    static class StringSettingsEntry extends SettingsEntry {
        private final Function<String, DataResult<?>> contentConverter;
        private final FancyTextField contentField;

        StringSettingsEntry(String name, String description, String associatedKey, Function<String, DataResult<?>> contentConverter, String defaultContent) {
            super(name, description, associatedKey);
            this.contentConverter = contentConverter;
            this.contentField = new FancyTextField(defaultContent);
            this.contentField.setBounds(0, 0, 90, 28);
            this.add(this.contentField);
        }

        @Override
        public DataResult<?> putContent(GameSettings gameSettings) {
            DataResult<?> result = this.contentConverter.apply(this.contentField.getText());
            result.ifPresent(value -> gameSettings.setValue(this.associatedKey, value));
            return result;
        }

        @Override
        public void onResize(int width, int height) {
            this.setSize(width, 60);
            this.contentField.setBounds(width - 120, 13, 90, 28);
        }
    }

    static class BooleanSettingsEntry extends SettingsEntry {
        private final ToggleButton toggleButton;

        BooleanSettingsEntry(String name, String description, String associatedKey, boolean defaultValue) {
            super(name, description, associatedKey);
            this.toggleButton = new ToggleButton();
            if (defaultValue) {
                this.toggleButton.toggle();
            }
            this.add(this.toggleButton);
        }

        @Override
        public DataResult<?> putContent(GameSettings gameSettings) {
            boolean bl = this.toggleButton.isOn();
            gameSettings.setValue(this.associatedKey, bl);
            return DataResult.success(bl);
        }

        @Override
        public void onResize(int width, int height) {
            this.setSize(width, 60);
            PuzzleUtil.setPosition(this.toggleButton, width - 80, 20);
        }
    }
}
