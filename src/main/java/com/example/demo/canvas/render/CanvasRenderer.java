package com.example.demo.canvas.render;

import com.example.demo.canvas.model.Canvas;

import java.util.ArrayList;
import java.util.List;

/**
 * Renders a {@link Canvas} into its textual representation surrounded by a
 * border frame:
 * <ul>
 *     <li>Top and bottom borders use {@code '-'} and span {@code width + 2}.</li>
 *     <li>Each content row is wrapped with {@code '|'} on the left and right.</li>
 * </ul>
 */
public final class CanvasRenderer {

    private static final char BORDER_HORIZONTAL = '-';
    private static final char BORDER_VERTICAL = '|';

    private CanvasRenderer() {
        // Utility class - no instances.
    }

    /** Renders the canvas as a list of lines (top border, rows, bottom border). */
    public static List<String> render(Canvas canvas) {
        int width = canvas.getWidth();
        int height = canvas.getHeight();

        String border = String.valueOf(BORDER_HORIZONTAL).repeat(width + 2);

        List<String> lines = new ArrayList<>(height + 2);
        lines.add(border);
        for (int y = 1; y <= height; y++) {
            StringBuilder row = new StringBuilder(width + 2);
            row.append(BORDER_VERTICAL);
            for (int x = 1; x <= width; x++) {
                row.append(canvas.get(x, y));
            }
            row.append(BORDER_VERTICAL);
            lines.add(row.toString());
        }
        lines.add(border);
        return lines;
    }
}

