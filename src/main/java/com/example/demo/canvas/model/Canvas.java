package com.example.demo.canvas.model;

import java.util.Arrays;

/**
 * A fixed-size drawing surface addressed with 1-based {@code (x, y)} coordinates.
 * <p>
 * {@code (1, 1)} is the top-left cell; {@code x} grows to the right and
 * {@code y} grows downward. Every cell starts blank (a space character).
 */
public class Canvas {

    /** The character used for empty cells. */
    public static final char BLANK = ' ';

    private final int width;
    private final int height;
    private final char[][] pixels; // [row = y][col = x], stored 0-based internally

    public Canvas(int width, int height) {
        if (width <= 0 || height <= 0) {
            throw new IllegalArgumentException("Canvas dimensions must be positive (got "
                    + width + "x" + height + ")");
        }
        this.width = width;
        this.height = height;
        this.pixels = new char[height][width];
        for (char[] row : pixels) {
            Arrays.fill(row, BLANK);
        }
    }

    public int getWidth() {
        return width;
    }

    public int getHeight() {
        return height;
    }

    /** Returns {@code true} if {@code (x, y)} lies within the canvas bounds. */
    public boolean contains(int x, int y) {
        return x >= 1 && x <= width && y >= 1 && y <= height;
    }

    /** Returns the character at {@code (x, y)}. */
    public char get(int x, int y) {
        requireInside(x, y);
        return pixels[y - 1][x - 1];
    }

    /** Sets the character at {@code (x, y)}. */
    public void set(int x, int y, char value) {
        requireInside(x, y);
        pixels[y - 1][x - 1] = value;
    }

    private void requireInside(int x, int y) {
        if (!contains(x, y)) {
            throw new IllegalArgumentException(
                    "Coordinate (" + x + "," + y + ") is outside the "
                            + width + "x" + height + " canvas");
        }
    }
}

