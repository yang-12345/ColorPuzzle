package me.yang.colorpuzzle.util;

import java.util.*;

public class BitArray {
    private int[] bits = new int[0];
    private int size = 0;

    public BitArray() {
    }

    public void putBit(int index, boolean bit) {
        checkNegativeIndex(index);
        int i = index / 32;
        if (index >= size) {
            size = 1 + index;
        }
        if (1 + i >= bits.length) {
            bits = Arrays.copyOf(bits, 1 + i);
        }
        bits[i] = putBit(bits[i], index % 32, bit);
    }

    public int size() {
        return size;
    }

    public void clear() {
        this.bits = new int[0];
        this.size = 0;
    }

    public boolean hasBit(int index) {
        return index >= 0 && index < size;
    }

    public boolean getBit(int index) {
        checkPositiveIndex(index);
        return get(index);
    }

    private boolean get(int index) {
        checkNegativeIndex(index);
        if (index >= size) {
            return false;
        }
        return (bits[index / 32] & (1 << (31 - index))) != 0;
    }

    public void putNextBit(boolean bit) {
        putBit(size, bit);
    }

    public void putNextByte(byte value) {
        for (int i = 0; i < 8; i++) {
            putNextBit((value & (1 << (7 - i))) != 0);
        }
    }

    public void putNextInteger(int value) {
        for (int i = 0; i < 32; i++) {
            putNextBit((value & (1 << (31 - i))) != 0);
        }
    }

    public void putNextFloat(float value) {
        putNextInteger(Float.floatToIntBits(value));
    }

    public byte getByte(int index) {
        checkPositiveIndex(index);
        byte value = 0;
        for (int i = 0; i < 8; i++) {
            value |= (byte) (get(i + index) ? 1 << (7 - i) : 0);
        }
        return value;
    }

    public int getInteger(int index) {
        checkPositiveIndex(index);
        int value = 0;
        for (int i = 0; i < 32; i++) {
            value |= get(i + index) ? 1 << (31 - i) : 0;
        }
        return value;
    }

    public float getFloat(int index) {
        checkPositiveIndex(index);
        return Float.intBitsToFloat(getInteger(index));
    }

    public String encode() {
        StringBuilder stringBuilder = new StringBuilder();
        for (int i = 0; i < size; i += 6) {
            byte b = 0;
            for (int j = 0; j < 6; j++) {
                b |= get(i + j) ? (byte) (1 << (5 - j)) : 0;
            }
            if (b < 10) {
                stringBuilder.append(b); // 0-9
            } else if (b < 36) {
                stringBuilder.append((char) (55 + b)); // A-Z
            } else if (b < 62) {
                stringBuilder.append((char) (61 + b)); // a-z
            } else if (b == 62) {
                stringBuilder.append('=');
            } else {
                stringBuilder.append('_');
            }
        }
        return stringBuilder.toString();
    }

    public static BitArray decode(String code) {
        BitArray bitArray = new BitArray();
        for (char c : code.toCharArray()) {
            byte b;
            if (c >= '0' && c <= '9') {
                b = (byte) (c - 48);
            } else if (c >= 'A' && c <= 'Z') {
                b = (byte) (c - 55);
            } else if (c >= 'a' && c <= 'z') {
                b = (byte) (c - 61);
            } else if (c == '=') {
                b = (byte) 62;
            } else if (c == '_') {
                b = (byte) 63;
            } else {
                throw new IllegalArgumentException("Found invalid char in BitArray code String: " + c);
            }
            for (int i = 0; i < 6; i++) {
                bitArray.putNextBit((b & (1 << (5 - i))) != 0);
            }
        }
        return bitArray;
    }

    public BitArray copy() {
        BitArray bitArray = new BitArray();
        for (int i = 0; i < size; i++) {
            bitArray.putBit(i, getBit(i));
        }
        return bitArray;
    }

    private static void checkNegativeIndex(int index) {
        if (index < 0) {
            throw new IllegalArgumentException("Index cannot be negative: " + index);
        }
    }

    private void checkPositiveIndex(int index) {
        if (index >= size) {
            throw new IllegalArgumentException("Index out of range 0-" + (size - 1) + ": " + index);
        }
    }

    private int putBit(int i, int index, boolean bit) {
        int j = 1 << (31 - index);
        return bit ? i | j : i & ~j;
    }

    @Override
    public String toString() {
        StringBuilder stringBuilder = new StringBuilder("[ ");
        String str;
        for (int i : bits) {
            str = Integer.toBinaryString(i);
            str = "00000000000000000000000000000000".substring(0, 32 - str.length()) + str;
            stringBuilder.append(str, 0, 8).append(" ")
                    .append(str, 8, 16).append(" ")
                    .append(str, 16, 24).append(" ")
                    .append(str, 24, 32).append(" ");
        }
        return stringBuilder.append("]").toString();
    }
}
