package me.yang.colorpuzzle.gui;

import me.yang.colorpuzzle.util.PuzzleUtil;

import java.awt.*;
import java.util.*;
import java.util.List;

/**
 * A hint label, which smoothly changes its size when changing text.
 */
public class HintLabel extends FancyLabel {
    private static final Map<String, List<String>> HINT_MAP = new HashMap<>();
    private final Random random = new Random();
    private String prevText = "";
    private int prevWidth = 25;
    private int currentWidth = 25;
    private long lastSettingTextTime;
    private long lastVibrationRequestedTime = System.nanoTime() - 1000000000L;
    private int centerX;

    public HintLabel() {
        super("");
    }

    @Override
    protected void paintComponent(Graphics g) {
        if (!this.getText().equals(this.prevText) && g instanceof Graphics2D graphics2D) {
            this.prevWidth = this.currentWidth;
            Rectangle rectangle = this.getFont().getStringBounds(this.getText(), graphics2D.getFontRenderContext()).getBounds();
            this.currentWidth = rectangle.width + 25;
            this.setSize(Math.max(500, 2 * this.centerX), 28);
            this.lastSettingTextTime = System.nanoTime();
            this.prevText = this.getText();
        }
        int i;
        long l = System.nanoTime() - this.lastSettingTextTime;
        if (l < 500000000L) {
            double d = 1.0D - l / 500000000.0D;
            i = (int) (this.prevWidth + (this.currentWidth - this.prevWidth) * (1.0D - d * d * d));
        } else {
            i = this.currentWidth;
        }
        g.setColor(new Color(237, 240, 237));
        g.fillRoundRect(1 + this.centerX - i / 2, 1, i - 2, this.getHeight() - 2, 20, 20);
        g.setColor(Color.LIGHT_GRAY);
        g.drawRoundRect(1 + this.centerX - i / 2, 1, i - 2, this.getHeight() - 2, 20, 20);
        g.setColor(Color.BLACK);
        g.setClip(1 + this.centerX - i / 2, 0, i - 2, this.getHeight());

        long m = System.nanoTime() - this.lastVibrationRequestedTime;
        int j, k;
        if (m < 500000000L) {
            double d = Math.sqrt(Math.sqrt(1.0D - PuzzleUtil.square(PuzzleUtil.square(m / 500000000.0D))));
            j = (int) (2.0D * d * Math.sin(l));
            k = (int) (2.0D * d * Math.sin(1.414D * l));
        } else {
            j = k = 0;
        }

        g.translate(j + this.centerX - this.getX() - (this.currentWidth - 25) / 2, 1 + k);
        super.paintComponent(g);
        g.translate(- j - this.centerX + this.getX() + (this.currentWidth - 25) / 2, -1 - k);
        g.setClip(null);
    }

    public void setCenterX(int x) {
        this.centerX = x;
        this.setSize(Math.max(500, 2 * this.centerX), this.getHeight());
    }

    public void setHint(String type) {
        if (!HINT_MAP.containsKey(type)) {
            this.setText("Text Not Found in Type '" + type + "'");
        }
        List<String> list = new ArrayList<>(HINT_MAP.get(type));
        list.remove(this.getText());
        if (!list.isEmpty()) {
            this.setText(list.get(this.random.nextInt(list.size())));
        }
    }

    public void vibrate() {
        this.lastVibrationRequestedTime = System.nanoTime();
    }

    public static void putHint(String type, String text) {
        if (!HINT_MAP.containsKey(type)) {
            HINT_MAP.put(type, new ArrayList<>());
        }
        HINT_MAP.get(type).add(text);
    }

    // Kawaii
    static {
        putHint("start", "欢迎来到Color Puzzle——精巧谜题在此");
        putHint("start", "欢迎来到Color Puzzle的世界");
        putHint("start", "点线交错，色彩相融——这里是Color Puzzle！");
        putHint("start", "终于来了吗？这里是Color Puzzle！");
        putHint("start", "Color Puzzle——by yang_12345");
        putHint("start", "Color Puzzle——by RikkaKawaii0612");
        putHint("start", "这里是……反色物语？");
        putHint("start", "欢迎来到C.P. ゲーム ~ カラーパズル ~（长得好像Galgame啊）");
        putHint("start", "在这里来一场黑与白、点与边的邂逅……");
        putHint("solving", "思索ing……");
        putHint("your_taking_too_long", "zzz……");
        putHint("your_taking_too_long", "继续思索ing……");
        putHint("your_taking_too_long", "嗯，看得出来有点难度……");
        putHint("your_taking_too_long", "我相信你。");
        putHint("your_taking_too_long", "……能不能快一点啊？");
        putHint("your_taking_too_long", "YOUR TAKING TOO LONG!!!");
        putHint("new_game_too_much", "还在筛种吗？");
        putHint("new_game_too_much", "人要学会随遇而安……");
        putHint("new_game_too_much", "不要挑食了啦！");
        putHint("new_game_too_much", "咱就是说，不会玩不是图的问题……");
        putHint("new_game_too_much", "别开新图啦……");
        putHint("new_game_too_much", "能不能停下？");
        putHint("new_game_too_much", "我知道你急于找一个好解的图，但你先别急");
        putHint("new_game_too_much", "刷种子好玩吗？");
        putHint("give_up", "You Lost!");
        putHint("give_up", "哈，这都解不出来吗~只好让我示范了哦~");
        putHint("give_up", "就这点本事吗~那还来玩什么谜题啊~");
        putHint("give_up", "好啦好啦，就知道你不会解，看好了哦——");
        putHint("give_up", "呐，这么简单的题都不会解的大哥哥真是杂~鱼~呢~");
        putHint("give_up", "真要我亲自示范才能满足吗……你这家伙~");
        putHint("give_up", "呐，这不就行了嘛，baka！");
        putHint("give_up", "唔，不会解吗……那就让我来吧——");
        putHint("give_up", "没事哒，人总要在失败中汲取经验！");
        putHint("give_up", "真拿你没办法……算了，还是给你看答案吧");
        putHint("give_up", "那就动用我的「邪王真眼」吧……爆ぜろリアル！弾けろシナプス！Vanishment This World！");
        putHint("give_up_failed", "哈，这都解不出来吗……其实……呃……我也不会解……");
        putHint("give_up_failed", "唔……我也不会解啦……");
        putHint("give_up_failed", "嘿嘿，让我看看这是什么……呜呜怎么这么难哇——");
        putHint("give_up_failed", "但是我拒绝。");
        putHint("give_up_failed", "自己解啦！——才不是因为我不会解呢……");
        putHint("give_up_failed", "我有一个绝佳的解法，可惜这里地方太小写不下");
        putHint("give_up_failed", "不就是Color Puzzle嘛，我来……诶？");
        putHint("give_up_failed", "这就是Color Puzzle吗？好厉害！（逃");
        putHint("give_up_failed", "不要就这样放弃口丫！（其实我也不会解（逃");
        putHint("give_up_failed", "……不要。");
        putHint("give_up_failed", "[404 Solution Not Found]");
        putHint("give_up_when_win", "你这不是会解吗……还来找我干嘛。");
        putHint("give_up_when_win", "不要麦若！");
        putHint("give_up_when_win", "最讨厌这种明明会解又故意问别人的人了……呜呜……");
        putHint("give_up_when_win", "……是忘了怎么解了吗？没事的哦。");
        putHint("give_up_when_win", "我 有 抑 郁 症");
        putHint("give_up_when_win", "自己的事情自己做嘛，何况你又会做！（恼");
        putHint("win", "You Won!");
        putHint("win", "Congratulations!");
        putHint("win", "好耶！解出来了！");
        putHint("win", "唔~主人真厉害！");
        putHint("win", "我趣，这么强？！");
        putHint("win", "反色大师啊");
        putHint("win", "还是Color Puzzle大佬。");
        putHint("win", "EZ Map [挥手]");
        putHint("win", "...哎我就打了把osu你怎么就解出来了啊喂");
        putHint("win", "恭喜喵！");
        putHint("win", "tql");
        putHint("switch_page_too_fast", "哎这页面切换动画是真帅吧……");
        putHint("switch_page_too_fast", "不要再玩这几个页面了啦！");
        putHint("switch_page_too_fast", "唔……被搞得晕头转向……");
        putHint("switch_page_too_fast", "哈利路大旋风！！！");
        putHint("switch_page_too_fast", "这么快的手速一定是打osu练出来的吧");
        putHint("switch_page_too_fast", "是我的错觉吗……我怎么感觉这个世界天旋地转……");
    }
}
