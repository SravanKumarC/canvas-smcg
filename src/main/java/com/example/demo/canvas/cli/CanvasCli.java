package com.example.demo.canvas.cli;

import com.example.demo.canvas.model.Canvas;
import com.example.demo.canvas.render.CanvasRenderer;
import com.example.demo.canvas.service.CanvasService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Scanner;

/**
 * Command Line Interface for the drawing program.
 * <p>
 * User-facing output is routed through the SLF4J logger (configured in
 * {@code logback.xml}); only the inline prompt uses {@code System.out} so the
 * cursor stays on the same line as the user's input.
 */
public class CanvasCli {

    private static final Logger logger = LoggerFactory.getLogger(CanvasCli.class);

    private static final String PROMPT = "enter command: ";

    private final CanvasService service;
    private final Scanner scanner;
    private boolean running;

    public CanvasCli() {
        this.service = new CanvasService();
        this.scanner = new Scanner(System.in);
        this.running = true;
        logger.debug("Canvas CLI initialized");
    }

    /** Prints an inline prompt (no newline) so user input stays on the same line. */
    private void print(String message) {
        System.out.print(message);
    }

    /** Logs a user-facing message via the configured logger. */
    private void println(String message) {
        logger.info(message);
    }

    /** Logs an empty line via the configured logger. */
    private void println() {
        logger.info("");
    }

    public void start() {
        logger.debug("Starting Canvas application");
        while (running) {
            print(PROMPT);
            if (!scanner.hasNextLine()) {
                break; // End of input stream.
            }
            String input = scanner.nextLine().trim();
            if (!input.isEmpty()) {
                logger.debug("Received command: {}", input);
                processCommand(input);
            }
        }
        scanner.close();
        logger.debug("Canvas application terminated");
    }

    private void processCommand(String input) {
        String[] parts = input.split("\\s+");
        String command = parts[0].toUpperCase();

        try {
            switch (command) {
                case "C" -> handleCreate(parts);
                case "L" -> handleLine(parts);
                case "R" -> handleRectangle(parts);
                case "B" -> handleFill(parts);
                case "Q" -> handleQuit();
                default -> {
                    logger.debug("Unknown command: {}", command);
                    println("Unknown command: " + command);
                }
            }
        } catch (IllegalArgumentException | IllegalStateException e) {
            logger.debug("Command failed: {}", e.getMessage());
            println("Error: " + e.getMessage());
        }
        println();
    }

    private void handleCreate(String[] parts) {
        requireArgs(parts, 3, "C w h");
        int width = parseInt(parts[1], "width");
        int height = parseInt(parts[2], "height");
        service.createCanvas(width, height);
        renderCurrent();
    }

    private void handleLine(String[] parts) {
        requireArgs(parts, 5, "L x1 y1 x2 y2");
        service.drawLine(
                parseInt(parts[1], "x1"), parseInt(parts[2], "y1"),
                parseInt(parts[3], "x2"), parseInt(parts[4], "y2"));
        renderCurrent();
    }

    private void handleRectangle(String[] parts) {
        requireArgs(parts, 5, "R x1 y1 x2 y2");
        service.drawRectangle(
                parseInt(parts[1], "x1"), parseInt(parts[2], "y1"),
                parseInt(parts[3], "x2"), parseInt(parts[4], "y2"));
        renderCurrent();
    }

    private void handleFill(String[] parts) {
        requireArgs(parts, 4, "B x y c");
        if (parts[3].length() != 1) {
            throw new IllegalArgumentException("Colour must be a single character");
        }
        service.bucketFill(parseInt(parts[1], "x"), parseInt(parts[2], "y"), parts[3].charAt(0));
        renderCurrent();
    }

    private void handleQuit() {
        println("Goodbye!");
        running = false;
        logger.debug("Quit command received");
    }

    private void renderCurrent() {
        Canvas canvas = service.getCanvas().orElseThrow();
        for (String line : CanvasRenderer.render(canvas)) {
            println(line);
        }
    }

    private void requireArgs(String[] parts, int expected, String usage) {
        if (parts.length != expected) {
            throw new IllegalArgumentException("Usage: " + usage);
        }
    }

    private int parseInt(String token, String field) {
        try {
            return Integer.parseInt(token);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Invalid " + field + ": '" + token + "'");
        }
    }

    public static void main(String[] args) {
        logger.debug("Canvas Application starting...");
        new CanvasCli().start();
    }
}

