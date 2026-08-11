package com.example.demo.canvas.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CanvasTest {

    @Nested
    @DisplayName("Construction")
    class Construction {

        @Test
        @DisplayName("Should create a canvas of the given size filled with blanks")
        void createsBlankCanvas() {
            Canvas canvas = new Canvas(3, 2);

            assertEquals(3, canvas.getWidth());
            assertEquals(2, canvas.getHeight());
            for (int y = 1; y <= 2; y++) {
                for (int x = 1; x <= 3; x++) {
                    assertEquals(Canvas.BLANK, canvas.get(x, y));
                }
            }
        }

        @Test
        @DisplayName("Should reject non-positive dimensions")
        void rejectsNonPositiveDimensions() {
            assertThrows(IllegalArgumentException.class, () -> new Canvas(0, 5));
            assertThrows(IllegalArgumentException.class, () -> new Canvas(5, 0));
            assertThrows(IllegalArgumentException.class, () -> new Canvas(-1, -1));
        }
    }

    @Nested
    @DisplayName("Bounds")
    class Bounds {

        @Test
        @DisplayName("contains() should reflect canvas bounds (1-based)")
        void containsReflectsBounds() {
            Canvas canvas = new Canvas(4, 3);

            assertTrue(canvas.contains(1, 1));
            assertTrue(canvas.contains(4, 3));
            assertFalse(canvas.contains(0, 1));
            assertFalse(canvas.contains(1, 0));
            assertFalse(canvas.contains(5, 1));
            assertFalse(canvas.contains(1, 4));
        }

        @Test
        @DisplayName("get()/set() should throw for out-of-bounds coordinates")
        void getSetOutOfBoundsThrows() {
            Canvas canvas = new Canvas(4, 3);

            assertThrows(IllegalArgumentException.class, () -> canvas.get(0, 1));
            assertThrows(IllegalArgumentException.class, () -> canvas.set(5, 1, 'x'));
        }
    }

    @Test
    @DisplayName("set() should update the addressed cell only")
    void setUpdatesCell() {
        Canvas canvas = new Canvas(3, 3);

        canvas.set(2, 2, 'x');

        assertEquals('x', canvas.get(2, 2));
        assertEquals(Canvas.BLANK, canvas.get(1, 1));
        assertEquals(Canvas.BLANK, canvas.get(3, 3));
    }
}

