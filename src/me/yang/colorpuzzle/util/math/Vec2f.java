package me.yang.colorpuzzle.util.math;

/**
 * A 2-dimension {@code float} vector.
 */
public record Vec2f(float x, float y) {
    public static final Vec2f ZERO = new Vec2f(0.0F, 0.0F);

    public Vec2f add(Vec2f vec2f) {
        return new Vec2f(this.x() + vec2f.x(), this.y() + vec2f.y());
    }

    public Vec2f multiply(float f) {
        return new Vec2f(f * this.x(), f * this.y());
    }
}
