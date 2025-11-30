package me.yang.colorpuzzle.util;

import me.yang.colorpuzzle.Main;
import me.yang.colorpuzzle.gui.VertexComponent;
import me.yang.colorpuzzle.util.math.*;

import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.io.IOException;
import java.net.URL;
import java.util.List;
import java.util.*;

public class PuzzleUtil {
    public static final Color TEXT_COLOR = new Color(65, 74, 94);
    public static final Font TEXT_FONT = new Font("Microsoft YaHei UI", Font.BOLD, 12);

    /**
     * Create a new random Graph with specified count of vertices, density, which
     * means the equal chance of existence of an edge between each two vertices,
     * reflexivity, which determines whether each vertex is connected with itself,
     * and a seed.
     *
     * <p>Each {@code Vertex} will be numbered from {@code 1} to {@code count}.
     *
     * @return a random {@code ClassicGraph}
     */
    public static ClassicGraph<VertexComponent, UndirectedEdge<VertexComponent>> createRandomGraph(int count, double density, boolean reflexive, long seed) {
        ClassicGraph<VertexComponent, UndirectedEdge<VertexComponent>> g = new ClassicGraph<>();
        if (count <= 0)
            return g;

        Random random = new Random(seed);
        VertexComponent v0;
        g.addVertex(v0 = new VertexComponent("1", nextVec2f(random)));
        if (reflexive)
            g.addEdge(UndirectedEdge.of(v0, v0));

        Set<VertexComponent> set;
        VertexComponent v, vertex;
        for (int i = 1; i < count; i++) {
            set = g.getVertices();
            g.addVertex(v = new VertexComponent(Integer.toString(i + 1), nextVec2f(random)));
            vertex = randomlyPick(random, set);
            for (VertexComponent u : set)
                if (u == vertex || random.nextDouble(1.0D) < density)
                    g.addEdge(UndirectedEdge.of(u, v));

            if (reflexive)
                g.addEdge(UndirectedEdge.of(v, v));
        }

        // Adjust size
        float minX = 2.0F, maxX = -1.0F, minY = 2.0F, maxY = -1.0F;
        Vec2f vec2f;
        for (Iterator<VertexComponent> iterator = g.vertexIterator(); iterator.hasNext(); ) {
            vec2f = iterator.next().getPosition();
            minX = Math.min(minX, vec2f.x());
            minY = Math.min(minY, vec2f.y());
            maxX = Math.max(maxX, vec2f.x());
            maxY = Math.max(maxY, vec2f.y());
        }
        float dx = 0.5F * (maxX - minX), dy = 0.5F * (maxY - minY);
        if (dx < 1.0E-7F || dy < 1.0E-7F) {
            return g;
        }
        float mx = 0.65F * (float) Math.sqrt(dx) / dx, my = 0.65F * (float) Math.sqrt(dy) / dy;
        float hx = minX + dx, hy = minY + dy;
        g.vertexIterator().forEachRemaining(v1 -> {
            Vec2f vec2f0 = v1.getPosition();
            v1.setPosition(new Vec2f((vec2f0.x() - hx) * mx + 0.5F, (vec2f0.y() - hy) * my + 0.5F));
        });
        return g;
    }

    /**
     * Solves a Color Puzzle with specified {@code Graph}.
     *
     * @return an {@code Optional} containing a {@code List} including vertices
     * that should be selected if there is a solution, or else an empty
     * {@code Optional} instance
     */
    public static <T> Optional<List<T>> solve(Graph<T, ?> g) {
        List<T> vertices = new ArrayList<>();
        g.vertexIterator().forEachRemaining(vertices::add);
        int n = g.size();
        if (n == 0) {
            return Optional.empty();
        }
        boolean[][] a = new boolean[n][n+1];
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                a[i][j] = g.areAdjacentWithDirection(vertices.get(i), vertices.get(j));
            }
        }
        for (int i = 0; i < n; i++) {
            a[i][n] = true;
        }
        return solveEquations(a).map(solution -> {
            List<T> list = new ArrayList<>();
            for (int i = 0; i < solution.size(); i++) {
                if (solution.get(i)) {
                    list.add(vertices.get(i));
                }
            }
            return list;
        });
    }

    /**
     * Solve a 0-1 equations.
     */
    private static Optional<List<Boolean>> solveEquations(boolean[][] a) {
        int n = a[0].length - 1; // rows
        if (a.length != n) {
            throw new IllegalArgumentException("Found a set of invalid coefficients while solving 0-1 equations");
        }
        if (n == 1) {
            return !a[0][0] && a[0][1] ? Optional.empty() : Optional.of(new ArrayList<>(List.of(a[0][1])));
        }

        // we have already proved that a reflexive Color Puzzle is solvable
        int r = -1, c = -1;
        label: for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                if (a[i][j]) {
                    r = i;
                    c = j;
                    break label;
                }
            }
        }
        // all the coefficients of variants are 0
        if (r == -1) {
            List<Boolean> list = new ArrayList<>();
            for (int i = 0; i < n; i++) {
                if (a[i][n]) {
                    return Optional.empty();
                }
                list.add(false);
            }
            return Optional.of(list);
        }
        // elimination of a variant and substitution
        boolean[][] m = new boolean[n-1][n];
        for (int i = 0; i <= n-1; i++) {
            if (i == r) continue;
            for (int j = 0; j <= n; j++) {
                if (j == c) continue;
                m[i > r ? i-1 : i][j > c ? j-1 : j] = a[i][j] ^ (a[i][c] && a[r][j]);
            }
        }
        // use elimination to create a loop
        Optional<List<Boolean>> optional = solveEquations(m);
        if (optional.isEmpty()) {
            return optional;
        }
        List<Boolean> list = optional.get();
        // calculate the variant which has just eliminated
        boolean bl = a[r][n];
        for (int i = 0; i < n; i++) {
            if (i == c) continue;
            bl = bl ^ (a[r][i] && list.get(i > c ? i-1 : i));
        }
        list.add(c, bl);
        return Optional.of(list);
    }

    /**
     * Optimized {@code Math.clamp(double, double, double)}. It still works
     * when min > max.
     *
     * @see Math#clamp(double, double, double)
     */
    public static double clamp(double value, double min, double max) {
        double d = Math.min(min, max);
        double e = Math.max(min, max);
        return Math.clamp(value, d, e);
    }

    /**
     * Linear interpolation.
     */
    public static double lerp(double start, double end, double delta) {
        return clamp(start + delta * (end - start), start, end);
    }

    /**
     * Just for convenience.
     */
    public static double square(double value) {
        return value * value;
    }

    /**
     * Just for convenience too.
     */
    public static double cube(double value) {
        return value * value * value;
    }

    /**
     * Create a random double value between {@code center - radius} (inclusive)
     * and {@code center + radius} (exclusive).
     */
    public static double nextDouble(Random random, double center, double radius) {
        return center + random.nextDouble(2.0D * radius) - radius;
    }

    public static Vec2f nextVec2f(Random random) {
        return nextVec2f(random, 1.0F, 1.0F);
    }

    public static Vec2f nextVec2f(Random random, float xBound, float yBound) {
        return new Vec2f(random.nextFloat(xBound), random.nextFloat(yBound));
    }

    public static <T> T randomlyPick(Random random, Collection<T> collection) {
        List<T> list = collection.stream().toList();
        return list.get(random.nextInt(list.size()));
    }

    public static Optional<URL> getPath(String path) {
        return Optional.ofNullable(Main.class.getResource(path));
    }

    public static ImageIcon getIcon(String path) {
        Optional<URL> optional = getPath(path);
        return optional.map(url -> {
            try {
                return new ImageIcon(ImageIO.read(url));
            } catch (IOException e) {
                return null;
            }
        }).orElse(null);
    }

    public static void setPosition(JComponent component, double x, double y) {
        component.setBounds((int) x, (int) y, component.getWidth(), component.getHeight());
    }

    public static void setPosition(JComponent component, int x, int y) {
        component.setBounds(x, y, component.getWidth(), component.getHeight());
    }

    /**
     * Encode a Color Puzzle to a {@code String} which is made up of 0-9, A-Z,
     * a-z, '=' and '_'. It will ignore the names of vertices.
     */
    //TODO: handle directed graph
    public static DataResult<String> encodePuzzle(Graph<VertexComponent, ? extends Edge<VertexComponent>> graph) {
        BitArray bitArray = new BitArray();
        List<VertexComponent> list = new ArrayList<>();
        graph.vertexIterator().forEachRemaining(list::add);
        list.sort(ColoredVertex::compareTo);
        // first byte: size
        int size = list.size();
        if (size > 127) {
            return DataResult.fail("Size of Graph out of range [0,127]: " + size);
        }
        bitArray.putNextByte((byte) size);
        // next bytes: position of vertices
        for (VertexComponent v : list) {
            bitArray.putNextFloat(v.getPosition().x());
            bitArray.putNextFloat(v.getPosition().y());
        }
        for (int i = 0; i < size; i++) {
            for (int j = i; j < size; j++) {
                bitArray.putNextBit(graph.areAdjacentWithDirection(list.get(i), list.get(j)));
            }
        }
        return DataResult.success(bitArray.encode());
    }

    /**
     * Decode a Color Puzzle from a {@code String} which is made up of 0-9, A-Z,
     * a-z, '=' and '_'. The vertices in graph will be numbered from 1 to size
     * of graph.
     */
    public static DataResult<ClassicGraph<VertexComponent, UndirectedEdge<VertexComponent>>> decodePuzzle(String code) {
        BitArray bitArray = BitArray.decode(code);
        int size = bitArray.getByte(0);
        if (size < 0) {
            return DataResult.fail("Size of Graph out of range [0,127]: " + size);
        }
        ClassicGraph<VertexComponent, UndirectedEdge<VertexComponent>> graph = new ClassicGraph<>();
        VertexComponent[] vertices = new VertexComponent[size];
        int index = -24; // 8 - 32
        float f, g;
        for (int i = 0; i < size; i++) {
            if (!bitArray.hasBit(index += 32)) {
                return DataResult.fail("Found data interrupted while adding vertices in index " + index);
            }
            f = bitArray.getFloat(index);
            if (f < 0.0F || f > 1.0F) {
                return DataResult.fail("Found vertex X-coordinate data out of range [0.0,1.0] in index " + index + ": " + f);
            }
            if (!bitArray.hasBit(index += 32)) {
                return DataResult.fail("Found data interrupted while adding vertices in index " + index);
            }
            g = bitArray.getFloat(index);
            if (g < 0.0F || g > 1.0F) {
                return DataResult.fail("Found vertex Y-coordinate data out of range [0.0,1.0] in index " + index + ": " + g);
            }
            vertices[i] = new VertexComponent(String.valueOf(1 + i),
                    new Vec2f(f, g));
            graph.addVertex(vertices[i]);
        }
        index += 32;
        for (int i = 0; i < size; i++) {
            for (int j = i; j < size; j++, index++) {
                if (!bitArray.hasBit(index)) {
                    return DataResult.fail("Found data interrupted while adding edges in index " + index);
                }
                if (bitArray.getBit(index)) {
                    graph.addEdge(UndirectedEdge.of(vertices[i], vertices[j]));
                }
            }
        }
        return DataResult.success(graph);
    }
}
