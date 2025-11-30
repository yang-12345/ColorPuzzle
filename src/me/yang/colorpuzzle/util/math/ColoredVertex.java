package me.yang.colorpuzzle.util.math;

/**
 * A vertex, which is used for Color Puzzle.
 *
 * @author yang_12345 a.k.a. RikkaKawaii0612
 */
public interface ColoredVertex extends Comparable<ColoredVertex> {
    String getName();

    Vec2f getPosition();

    boolean isInverted();

    void invert();

    @Override
    default int compareTo(ColoredVertex v) {
        int i = getName().compareTo(v.getName());
        return i == 0 ? Integer.compare(hashCode(), v.hashCode()) : i;
    }
}
