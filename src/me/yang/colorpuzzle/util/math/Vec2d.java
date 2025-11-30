package me.yang.colorpuzzle.util.math;

/**
 * A 2-dimension {@code double} vector.
 */
public record Vec2d(double x, double y) {
    public static final Vec2d ZERO = new Vec2d(0.0D, 0.0D);

    public Vec2d add(Vec2d vec2f) {
        return new Vec2d(this.x() + vec2f.x(), this.y() + vec2f.y());
    }

    public Vec2d multiply(double f) {
        return new Vec2d(f * this.x(), f * this.y());
    }
}
