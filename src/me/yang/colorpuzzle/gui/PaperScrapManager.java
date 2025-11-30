package me.yang.colorpuzzle.gui;

import me.yang.colorpuzzle.util.PuzzleUtil;
import me.yang.colorpuzzle.util.math.Vec2d;
import me.yang.colorpuzzle.util.math.Vec2f;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * A manager, which controls paper scraps falling when winning.
 * The rotation of paper scraps actually doesn't work correctly, but it really
 * behaves well. Therefore, it is unnecessary for me to fix it, at least in my
 * opinion.
 *
 * @author yang_12345 a.k.a. RikkaKawaii0612
 */
public class PaperScrapManager {
    private static final Color[] SCRAP_COLORS = {new Color(192, 64, 0), new Color(192, 128, 192), new Color(192, 128, 0), new Color(32, 160, 0), new Color(32, 96, 224)};
    private final Random random = new Random();
    private final List<PaperScrap> scraps;
    private long lastTickingTime = Long.MIN_VALUE;
    private Vec2f panelSize = Vec2f.ZERO;

    public PaperScrapManager() {
        this.scraps = new ArrayList<>();
    }

    public void updateSize(int width, int height) {
        this.panelSize = new Vec2f(width, height);
    }

    /**
     * Spawn paper scraps. This method should be invoked when winning.
     *
     * @param count the number of paper scraps
     * @param size the basic size, which actually randomly varies, of paper
     *             scraps.
     */
    public void spawnScraps(int count, Vec2d size) {
        for (int i = 0; i < count; i++) {
            this.scraps.add(new PaperScrap(size.multiply(0.5D + random.nextDouble(1.0D)),
                    new Vec2d(PuzzleUtil.nextDouble(random, 0.5D * panelSize.x(), 0.55D * panelSize.x()), PuzzleUtil.nextDouble(random, -0.5D * panelSize.y(), 0.5D * panelSize.y())),
                    new Vec2d(PuzzleUtil.nextDouble(random, 0.0D, 20.0D), PuzzleUtil.nextDouble(random, 70.0D, 20.0D)),
                    new Vec2d(random.nextDouble(2.0D * Math.PI), random.nextDouble(Math.PI)),
                    new Vec2d(PuzzleUtil.nextDouble(random, 0.0D, 3.0D), PuzzleUtil.nextDouble(random, 0.0D, 6.0D))));
        }
    }

    /**
     * Tick the status of paper scraps.
     */
    public void tick() {
        long l = System.nanoTime();
        if (this.lastTickingTime == Long.MIN_VALUE) {
            this.lastTickingTime = l;
            return;
        }
        List<PaperScrap> list = new ArrayList<>();
        this.scraps.forEach(paperScrap -> {
            paperScrap.tick((l - this.lastTickingTime) / 1.0E9D);
            if ((paperScrap.position.y() > this.panelSize.y() + 20)) {
                list.add(paperScrap);
            }
        });
        this.scraps.removeAll(list);
        this.lastTickingTime = l;
    }

    public void render(Graphics g) {
        this.scraps.forEach(paperScrap -> paperScrap.render(g));
    }

    public static class PaperScrap {
        private final Vec2d size;
        private final Color color;
        private final double accelerationPhase; // used for random acceleration
        private final double accelerationFactor; // used for random acceleration too
        private Vec2d position;
        private Vec2d velocity;
        private Vec2d rotation;
        private Vec2d rev;

        public PaperScrap(Vec2d size, Vec2d position, Vec2d velocity, Vec2d rotation, Vec2d rev) {
            this.size = size;
            this.position = position;
            this.velocity = velocity;
            this.rotation = rotation;
            this.rev = rev;
            Random random = new Random();
            this.color = SCRAP_COLORS[random.nextInt(SCRAP_COLORS.length)];
            this.accelerationPhase = random.nextDouble(2 * Math.PI);
            this.accelerationFactor = PuzzleUtil.nextDouble(random, 40.0D, 20.0D);
        }

        public void tick(double duration /* unit: s */) {
            this.position = this.position.add(this.velocity.multiply(duration));
            this.rotation = this.rotation.add(this.rev.multiply(duration));
            this.velocity = this.velocity.add(new Vec2d(duration * this.accelerationFactor * Math.sin(this.accelerationPhase + this.position.y() * 0.05D), 0.0D));
        }

        // Yes, it doesn't work correctly but looks nice.
        public Polygon toPolygon() {
            int[] xPoints = new int[4], yPoints = new int[4];
            xPoints[0] = (int) (this.position.x() + this.size.x() * Math.cos(this.rotation.x()));
            xPoints[1] = (int) (this.position.x() + this.size.x() * Math.cos(this.rotation.y()));
            xPoints[2] = (int) (this.position.x() - this.size.x() * Math.cos(this.rotation.x()));
            xPoints[3] = (int) (this.position.x() - this.size.x() * Math.cos(this.rotation.y()));
            yPoints[0] = (int) (this.position.y() + this.size.y() * Math.sin(this.rotation.x()));
            yPoints[1] = (int) (this.position.y() + this.size.y() * Math.cos(this.rotation.y()));
            yPoints[2] = (int) (this.position.y() - this.size.y() * Math.sin(this.rotation.x()));
            yPoints[3] = (int) (this.position.y() - this.size.y() * Math.cos(this.rotation.y()));
            return new Polygon(xPoints, yPoints, 4);
        }

        public void render(Graphics g) {
            Color color = g.getColor();
            g.setColor(this.color);
            g.fillPolygon(this.toPolygon());
            g.setColor(color);
        }
    }
}
