package com.example.demo.canvas.render;

import com.example.demo.canvas.model.Canvas;
import com.example.demo.canvas.service.CanvasService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CanvasRendererTest {

    private static String frame(Canvas canvas) {
        return String.join("\n", CanvasRenderer.render(canvas));
    }

    @Test
    @DisplayName("Should render a blank canvas with a border frame")
    void rendersBlankCanvas() {
        Canvas canvas = new Canvas(20, 4);

        String expected = """
                ----------------------
                |                    |
                |                    |
                |                    |
                |                    |
                ----------------------""";

        assertEquals(expected, frame(canvas));
    }

    @Test
    @DisplayName("Border width should be canvas width + 2")
    void borderMatchesWidth() {
        Canvas canvas = new Canvas(5, 1);

        String expected = """
                -------
                |     |
                -------""";

        assertEquals(expected, frame(canvas));
    }

    @Test
    @DisplayName("Should reproduce the full example session from the specification")
    void reproducesExampleSession() {
        CanvasService service = new CanvasService();

        service.createCanvas(20, 4);
        service.drawLine(1, 2, 6, 2);
        service.drawLine(6, 3, 6, 4);
        service.drawRectangle(14, 1, 18, 3);
        Canvas canvas = service.bucketFill(10, 3, 'o');

        String expected = """
                ----------------------
                |oooooooooooooxxxxxoo|
                |xxxxxxooooooox   xoo|
                |     xoooooooxxxxxoo|
                |     xoooooooooooooo|
                ----------------------""";

        assertEquals(expected, frame(canvas));
    }

    @Test
    @DisplayName("Should render intermediate state after drawing lines")
    void rendersAfterLines() {
        CanvasService service = new CanvasService();
        service.createCanvas(20, 4);
        service.drawLine(1, 2, 6, 2);
        Canvas canvas = service.drawLine(6, 3, 6, 4);

        String expected = """
                ----------------------
                |                    |
                |xxxxxx              |
                |     x              |
                |     x              |
                ----------------------""";

        assertEquals(expected, frame(canvas));
    }
}

