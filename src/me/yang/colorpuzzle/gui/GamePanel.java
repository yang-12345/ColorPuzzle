package me.yang.colorpuzzle.gui;

import me.yang.colorpuzzle.util.DataResult;
import me.yang.colorpuzzle.util.PuzzleUtil;
import me.yang.colorpuzzle.util.math.*;

import java.awt.*;
import java.util.Iterator;
import java.util.Random;

/**
 * The panel of main game.
 */
public class GamePanel extends FancyPanel {
    private final Random random = new Random();
    private final FancyLabel seedLabel;
    private final FancyLabel fpsLabel;
    private final PaperScrapManager paperScrapManager;

    private Graph<VertexComponent, ? extends Edge<VertexComponent>> graph;
    private boolean justOpenedGame = true;
    private int selectingCount = 0;
    private int newGameCount = -1;
    private boolean gaveUp = false;
    private long lastWinningTime = System.nanoTime() - 1000000000L;
    private boolean won = false;
    protected long lastGiveUpFailedTime = System.nanoTime() - 1000000000L;

    private long fpsRenderingTimer = System.nanoTime();
    private int fps = 0;

    public GamePanel(MainPanel parent) {
        super(parent);
        this.setLayout(null);
        this.setBackground(new Color(255, 255, 255, 0));
        this.seedLabel = new FancyLabel("");
        this.seedLabel.setForeground(Color.LIGHT_GRAY);
        this.seedLabel.setBounds(5, 0, 1000, 28);
        this.add(this.seedLabel);
        this.fpsLabel = new FancyLabel("FPS: ??");
        this.fpsLabel.setForeground(Color.LIGHT_GRAY);
        this.fpsLabel.setBounds(5, 18, 200, 28);
        this.add(this.fpsLabel);
        this.paperScrapManager = new PaperScrapManager();
    }

    public void giveUp() {
        PuzzleUtil.solve(this.graph).ifPresentOrElse(list -> {
            boolean bl = this.won; // during selecting vertices, this.won will become true, so this field comes
            this.graph.vertexIterator().forEachRemaining(v -> {
                if (v.isVertexSelected())
                    select(v, false);

                if (list.contains(v))
                    select(v, true);
            });
            if (!this.gaveUp)
                if (bl)
                    this.setHint("give_up_when_win");
                else {
                    this.setHint("give_up");
                    this.gaveUp = true;
                }
        }, this::giveUpFailed);
    }

    public void giveUpFailed() {
        if (!this.won) {
            this.setHint("give_up_failed");
        }
        this.lastGiveUpFailedTime = System.nanoTime();
    }

    public void reset() {
        this.graph.vertexIterator().forEachRemaining(v -> {
            if (v.isVertexSelected()) {
                select(v, false);
            }
        });
    }

    public void newGame(int count, double density, boolean reflexivity) {
        this.newGame(count, density, reflexivity, this.random.nextLong());
    }

    // Create a new game
    public void newGame(int count, double density, boolean reflexivity, long seed) {
        String str = (this.parent.getGameSettings().getLong("seed") == 0L ? "随机种子：" : "使用种子：") + seed;
        this.seedLabel.setText(str);
        ClassicGraph<VertexComponent, UndirectedEdge<VertexComponent>> graph = PuzzleUtil.createRandomGraph(count, density, reflexivity, seed);
        this.newGame(graph);
    }

    public void newGame(String code) {
        this.seedLabel.setText("使用代码：" + code);
        DataResult<ClassicGraph<VertexComponent, UndirectedEdge<VertexComponent>>> dataResult = PuzzleUtil.decodePuzzle(code);
        dataResult.ifPresent(this::newGame);
    }

    public void newGame(ClassicGraph<VertexComponent, UndirectedEdge<VertexComponent>> graph) {
        if (this.graph != null) {
            this.graph.vertexIterator().forEachRemaining(this::remove);
            this.graph.clear();
        }
        this.won = false;
        this.gaveUp = false;
        this.graph = graph;

        for (VertexComponent v : graph.getVertices()) {
            v.onPanelResized(getWidth(), getHeight());
            v.addActionListener(e -> select(v, true));
            this.add(v);
        }
        this.selectingCount = 0;
        this.newGameCount++;
        if (this.newGameCount > 0)
            if (this.newGameCount % 5 == 0)
                this.setHint("new_game_too_much");
            else if (this.newGameCount < 5 && !this.justOpenedGame)
                this.setHint("solving");
        this.justOpenedGame = false;
    }

    public void select(String name, boolean triggerWinning) {
        VertexComponent v;
        Iterator<VertexComponent> iterator = this.graph.vertexIterator();
        while (iterator.hasNext())
            if ((v = iterator.next()).getName().equals(name)) {
                this.select(v, triggerWinning);
                break;
            }
    }

    public void select(VertexComponent v, boolean triggerWinning) {
        this.justOpenedGame = false;
        this.newGameCount = 0;
        v.selectVertex();
        this.selectingCount++;
        this.graph.getAdjacentVertices(v).forEach(VertexComponent::invert);

        if (!this.won && !this.gaveUp)
            if (this.selectingCount == 40)
                this.setHint("your_taking_too_long");
            else if (this.selectingCount < 40)
                this.setHint("solving");

        if (triggerWinning) {
            if (!this.won)
                this.checkWinning();
            v.highlight();
        }
    }

    private void checkWinning() {
        boolean bl = true;
        Iterator<VertexComponent> it = this.graph.vertexIterator();
        while (it.hasNext()) {
            VertexComponent vertexComponent = it.next();
            if (!vertexComponent.isInverted()) {
                bl = false;
                break;
            }
        }
        if (bl) {
            this.won = true;
            this.lastWinningTime = System.nanoTime();
            this.setHint("win");
            this.paperScrapManager.spawnScraps(40, new Vec2d(6.0D, 3.0D));
        }
    }

    public DataResult<String> encodePuzzle() {
        return PuzzleUtil.encodePuzzle(this.graph);
    }

    @Override
    public void paintComponent(Graphics g) {
        ((Graphics2D) g).setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        this.paintBackground(g);
        this.fps++;
        long l = System.nanoTime();
        if (l - this.fpsRenderingTimer >= 1000000000L) {
            this.fpsLabel.setText("FPS: " + this.fps);
            this.fpsRenderingTimer = l;
            this.fps = 0;
        }
        super.paintComponent(g);
        VertexComponent v1, v2;
        g.setColor(Color.GRAY);
        Iterator<? extends Edge<VertexComponent>> iterator = this.graph.edgeIterator();
        while (iterator.hasNext()) {
            Edge<VertexComponent> edge = iterator.next();
            v1 = edge.u();
            v2 = edge.v();
            int x1 = v1.getX(), x2 = v2.getX(),
                    y1 = v1.getY(), y2 = v2.getY();
            g.setColor(Color.GRAY);
            // Manage Edge Highlights while hovering or selecting
            double d = Math.min(
                    Math.min(1.0D - 0.5D * v1.getAnimationProgress(), Math.min(1.0D, (System.nanoTime() - v1.getHighlightTime()) / 600000000.0D)),
                    Math.min(1.0D - 0.5D * v2.getAnimationProgress(), Math.min(1.0D, (System.nanoTime() - v2.getHighlightTime()) / 600000000.0D)));
            int i = 16 + (int) (d * d * 142.0D);
            Color color = new Color(i, i, i);
            g.setColor(color);
            g.drawLine(x1 + 15, y1 + 15, x2 + 15, y2 + 15);
        }

        g.setColor(Color.BLACK);

        this.paperScrapManager.updateSize(this.getWidth(), this.getHeight());
        this.paperScrapManager.tick();
        this.paperScrapManager.render(g);
    }

    private void paintBackground(Graphics g) {
        g.setColor(Color.WHITE);
        g.fillRect(0, 0, this.getWidth(), this.getHeight());
        this.paintWinningEffect(g);
        g.setColor(Color.BLACK);
    }

    private void paintWinningEffect(Graphics g) {
        long l = System.nanoTime() - this.lastWinningTime;
        if (l > 800000000L) return;
        int i = (int) PuzzleUtil.lerp(48.0D, 0.0D, l / 800000000.0D);
        Graphics2D g2d = (Graphics2D) g;
        Paint paint = g2d.getPaint();
        GradientPaint gradientPaint = new GradientPaint(0, this.getHeight(),
                new Color(32, 224, 40, i), 0, 0, new Color(32, 224, 40, 0));
        g2d.setPaint(gradientPaint);
        g.fillRect(0, 0, this.getWidth(), this.getHeight());
        g2d.setPaint(paint);
    }

    public void onUpdateGameSettings() {
        this.newGameCount = 0;
    }

    public void setHint(String hintType) {
        this.parent.setRandomHint(hintType);
    }

    public void onResize(int width, int height) {
        this.graph.vertexIterator().forEachRemaining(v -> v.onPanelResized(width, height));
    }
}
