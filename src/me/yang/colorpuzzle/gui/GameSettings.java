package me.yang.colorpuzzle.gui;

import java.util.HashMap;
import java.util.Map;

/**
 * A set of arguments of a game.
 */
public class GameSettings {
    private final Map<String, Object> values;

    public GameSettings() {
        this.values = new HashMap<>();
        // Default Values
        this.setValue("code", "");
        this.setValue("seed", 0L);
        this.setValue("vertices_count", 7);
        this.setValue("edges_density", 0.3D);
        this.setValue("reflexivity", true);
    }

    public int getInteger(String key) {
        Object o = this.values.get(key);
        if (o == null) {
            throw new IllegalArgumentException("No key '" + key + "' found while trying to get int value");
        } else if (!(o instanceof Integer)) {
            throw new IllegalArgumentException("Found non-int value of key '" + key + "'");
        }
        return (int) o;
    }

    public long getLong(String key) {
        Object o = this.values.get(key);
        if (o == null) {
            throw new IllegalArgumentException("No key '" + key + "' found while trying to get long value");
        } else if (!(o instanceof Long)) {
            throw new IllegalArgumentException("Found non-long value of key '" + key + "'");
        }
        return (long) o;
    }

    public double getDouble(String key) {
        Object o = this.values.get(key);
        if (o == null) {
            throw new IllegalArgumentException("No key '" + key + "' found while trying to get double value");
        } else if (!(o instanceof Double)) {
            throw new IllegalArgumentException("Found non-double value of key '" + key + "'");
        }
        return (double) o;
    }

    public boolean getBoolean(String key) {
        Object o = this.values.get(key);
        if (o == null) {
            throw new IllegalArgumentException("No key '" + key + "' found while trying to get double value");
        } else if (!(o instanceof Boolean)) {
            throw new IllegalArgumentException("Found non-boolean value of key '" + key + "'");
        }
        return (boolean) o;
    }

    public Object getValue(String key) {
        Object o = this.values.get(key);
        if (o == null) {
            throw new IllegalArgumentException("No key '" + key + "' found while trying to get double value");
        }
        return o;
    }

    @SuppressWarnings("unchecked")
    public <T> T getValue(String key, Class<T> clazz) {
        Object o = this.getValue(key);
        if (o.getClass() != clazz) {
            throw new IllegalArgumentException("Found " + o.getClass() + " value of key '" + key + "' instead of " + clazz);
        }
        return (T) o;
    }

    public void setValue(String key, Object value) {
        this.values.put(key, value);
    }
}
