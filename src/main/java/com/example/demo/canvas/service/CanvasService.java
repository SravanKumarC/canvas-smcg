package com.example.demo.canvas.service;

import com.example.demo.canvas.model.Canvas;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Optional;

/**
 * Business logic for the drawing program. Owns the current {@link Canvas} and
 * applies drawing commands to it.
 * <p>
 * All coordinates are 1-based, matching the command syntax.
 */
public class CanvasService {

    private static final Logger logger = LoggerFactory.getLogger(CanvasService.class);

    /** Character used to draw lines and rectangle edges. */
    private static final char LINE_COLOUR = 'x';

    private Canvas canvas;

    /** Creates (or replaces) the current canvas. */
    public Canvas createCanvas(int width, int height) {
        this.canvas = new Canvas(width, height);
        logger.debug("Created canvas {}x{}", width, height);
        return this.canvas;
    }

    /** Returns the current canvas, if one has been created. */
    public Optional<Canvas> getCanvas() {
        return Optional.ofNullable(canvas);
    }

    /**
     * Draws a horizontal or vertical line of {@code 'x'} between the two points.
     * Diagonal lines are rejected.
     */
    public Canvas drawLine(int x1, int y1, int x2, int y2) {
        Canvas c = requireCanvas();
        requireInside(c, x1, y1);
        requireInside(c, x2, y2);
        if (x1 != x2 && y1 != y2) {
            throw new IllegalArgumentException("Only horizontal or vertical lines are supported");
        }

        if (x1 == x2) {
            int from = Math.min(y1, y2);
            int to = Math.max(y1, y2);
            for (int y = from; y <= to; y++) {
                c.set(x1, y, LINE_COLOUR);
            }
        } else {
            int from = Math.min(x1, x2);
            int to = Math.max(x1, x2);
            for (int x = from; x <= to; x++) {
                c.set(x, y1, LINE_COLOUR);
            }
        }
        logger.debug("Drew line ({},{})-({},{})", x1, y1, x2, y2);
        return c;
    }

    /**
     * Draws a rectangle whose opposite corners are the two points. The corners
     * are normalised, so any two opposite corners are accepted.
     */
    public Canvas drawRectangle(int x1, int y1, int x2, int y2) {
        Canvas c = requireCanvas();
        requireInside(c, x1, y1);
        requireInside(c, x2, y2);

        int left = Math.min(x1, x2);
        int right = Math.max(x1, x2);
        int top = Math.min(y1, y2);
        int bottom = Math.max(y1, y2);

        drawLine(left, top, right, top);         // top edge
        drawLine(left, bottom, right, bottom);   // bottom edge
        drawLine(left, top, left, bottom);       // left edge
        drawLine(right, top, right, bottom);     // right edge

        logger.debug("Drew rectangle ({},{})-({},{})", x1, y1, x2, y2);
        return c;
    }

    /**
     * Flood-fills the region connected to {@code (x, y)} (4-directionally) with
     * {@code colour}, replacing the colour currently at that point.
     */
    public Canvas bucketFill(int x, int y, char colour) {
        Canvas c = requireCanvas();
        requireInside(c, x, y);

        char target = c.get(x, y);
        if (target == colour) {
            return c; // Already the requested colour - nothing to do.
        }

        Deque<int[]> stack = new ArrayDeque<>();
        stack.push(new int[]{x, y});
        while (!stack.isEmpty()) {
            int[] point = stack.pop();
            int px = point[0];
            int py = point[1];
            if (!c.contains(px, py) || c.get(px, py) != target) {
                continue;
            }
            c.set(px, py, colour);
            stack.push(new int[]{px + 1, py});
            stack.push(new int[]{px - 1, py});
            stack.push(new int[]{px, py + 1});
            stack.push(new int[]{px, py - 1});
        }
        logger.debug("Bucket filled from ({},{}) with '{}'", x, y, colour);
        return c;
    }

    private Canvas requireCanvas() {
        if (canvas == null) {
            throw new IllegalStateException("No canvas exists. Create one first using 'C w h'.");
        }
        return canvas;
    }

    private void requireInside(Canvas c, int x, int y) {
        if (!c.contains(x, y)) {
            throw new IllegalArgumentException(
                    "Coordinate (" + x + "," + y + ") is outside the "
                            + c.getWidth() + "x" + c.getHeight() + " canvas");
        }
    }
}

