package com.example.demo.canvas.service;

import com.example.demo.canvas.model.Canvas;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CanvasServiceTest {

    private CanvasService service;

    @BeforeEach
    void setUp() {
        service = new CanvasService();
    }

    @Nested
    @DisplayName("Create canvas")
    class CreateCanvas {

        @Test
        @DisplayName("Should create a canvas of the requested size")
        void createsCanvas() {
            Canvas canvas = service.createCanvas(20, 4);

            assertEquals(20, canvas.getWidth());
            assertEquals(4, canvas.getHeight());
            assertTrue(service.getCanvas().isPresent());
        }

        @Test
        @DisplayName("Should have no canvas before creation")
        void noCanvasInitially() {
            assertTrue(service.getCanvas().isEmpty());
        }

        @Test
        @DisplayName("Should reject invalid dimensions")
        void rejectsInvalidDimensions() {
            assertThrows(IllegalArgumentException.class, () -> service.createCanvas(0, 5));
            assertThrows(IllegalArgumentException.class, () -> service.createCanvas(5, -1));
        }

        @Test
        @DisplayName("Should replace the canvas on subsequent create (clean state)")
        void replacesCanvas() {
            service.createCanvas(5, 5);
            service.drawLine(1, 1, 5, 1);

            Canvas fresh = service.createCanvas(3, 3);
            assertEquals(Canvas.BLANK, fresh.get(1, 1));
        }
    }

    @Nested
    @DisplayName("Draw line")
    class DrawLine {

        @Test
        @DisplayName("Should draw a horizontal line of 'x'")
        void drawsHorizontal() {
            service.createCanvas(6, 3);
            Canvas c = service.drawLine(1, 2, 6, 2);

            for (int x = 1; x <= 6; x++) {
                assertEquals('x', c.get(x, 2));
            }
            assertEquals(Canvas.BLANK, c.get(1, 1));
        }

        @Test
        @DisplayName("Should draw a vertical line of 'x'")
        void drawsVertical() {
            service.createCanvas(6, 4);
            Canvas c = service.drawLine(6, 3, 6, 4);

            assertEquals('x', c.get(6, 3));
            assertEquals('x', c.get(6, 4));
        }

        @Test
        @DisplayName("Should draw the same line regardless of endpoint order")
        void drawsRegardlessOfOrder() {
            service.createCanvas(6, 3);
            Canvas c = service.drawLine(6, 2, 1, 2);

            for (int x = 1; x <= 6; x++) {
                assertEquals('x', c.get(x, 2));
            }
        }

        @Test
        @DisplayName("Should reject diagonal lines")
        void rejectsDiagonal() {
            service.createCanvas(6, 6);
            assertThrows(IllegalArgumentException.class, () -> service.drawLine(1, 1, 3, 3));
        }

        @Test
        @DisplayName("Should reject out-of-bounds coordinates")
        void rejectsOutOfBounds() {
            service.createCanvas(6, 3);
            assertThrows(IllegalArgumentException.class, () -> service.drawLine(1, 1, 7, 1));
        }

        @Test
        @DisplayName("Should require a canvas")
        void requiresCanvas() {
            assertThrows(IllegalStateException.class, () -> service.drawLine(1, 1, 2, 1));
        }
    }

    @Nested
    @DisplayName("Draw rectangle")
    class DrawRectangle {

        @Test
        @DisplayName("Should draw only the border of the rectangle")
        void drawsBorderOnly() {
            service.createCanvas(10, 5);
            Canvas c = service.drawRectangle(2, 2, 6, 4);

            // Corners
            assertEquals('x', c.get(2, 2));
            assertEquals('x', c.get(6, 2));
            assertEquals('x', c.get(2, 4));
            assertEquals('x', c.get(6, 4));
            // An edge cell
            assertEquals('x', c.get(4, 2));
            // Interior remains blank
            assertEquals(Canvas.BLANK, c.get(4, 3));
        }

        @Test
        @DisplayName("Should accept opposite corners in any order")
        void acceptsAnyCorners() {
            service.createCanvas(10, 5);
            Canvas c = service.drawRectangle(6, 4, 2, 2);

            assertEquals('x', c.get(2, 2));
            assertEquals('x', c.get(6, 4));
            assertEquals(Canvas.BLANK, c.get(4, 3));
        }

        @Test
        @DisplayName("Should require a canvas")
        void requiresCanvas() {
            assertThrows(IllegalStateException.class, () -> service.drawRectangle(1, 1, 2, 2));
        }
    }

    @Nested
    @DisplayName("Bucket fill")
    class BucketFill {

        @Test
        @DisplayName("Should fill the connected blank region")
        void fillsConnectedRegion() {
            service.createCanvas(3, 3);
            Canvas c = service.bucketFill(1, 1, 'o');

            for (int y = 1; y <= 3; y++) {
                for (int x = 1; x <= 3; x++) {
                    assertEquals('o', c.get(x, y));
                }
            }
        }

        @Test
        @DisplayName("Should not cross a line boundary")
        void respectsBoundaries() {
            service.createCanvas(3, 1);
            service.drawLine(2, 1, 2, 1); // single 'x' barrier at (2,1)

            Canvas c = service.bucketFill(1, 1, 'o');

            assertEquals('o', c.get(1, 1));
            assertEquals('x', c.get(2, 1));   // barrier untouched
            assertEquals(Canvas.BLANK, c.get(3, 1)); // other side not filled
        }

        @Test
        @DisplayName("Should be a no-op when filling with the same colour")
        void noOpForSameColour() {
            service.createCanvas(2, 2);
            Canvas c = service.bucketFill(1, 1, Canvas.BLANK);

            assertEquals(Canvas.BLANK, c.get(1, 1));
        }

        @Test
        @DisplayName("Should reject out-of-bounds start point")
        void rejectsOutOfBounds() {
            service.createCanvas(3, 3);
            assertThrows(IllegalArgumentException.class, () -> service.bucketFill(4, 1, 'o'));
        }

        @Test
        @DisplayName("Should require a canvas")
        void requiresCanvas() {
            assertThrows(IllegalStateException.class, () -> service.bucketFill(1, 1, 'o'));
        }
    }
}

