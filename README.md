# Canvas Drawing Program

A command-line drawing program. Create a canvas, draw lines and rectangles, flood-fill
regions, and quit.

## Quick Start

```bash
chmod +x start.sh
./start.sh          # or: sh start.sh   (if the exec bit was stripped on extract)
```

**Requirements:** Java 21+ on `PATH`, and internet access on first run so Gradle can
download dependencies.

## Commands

| Command         | Description |
|-----------------|-------------|
| `C w h`         | Create a new canvas of width `w` and height `h`. |
| `L x1 y1 x2 y2` | Draw a horizontal or vertical line of `x` from `(x1,y1)` to `(x2,y2)`. |
| `R x1 y1 x2 y2` | Draw a rectangle with opposite corners `(x1,y1)` and `(x2,y2)`. |
| `B x y c`       | Bucket-fill the area connected to `(x,y)` with colour `c`. |
| `Q`             | Quit the program. |

Coordinates are **1-based**: `(1,1)` is the top-left cell.

## Example Session

```
enter command: C 20 4
----------------------
|                    |
|                    |
|                    |
|                    |
----------------------

enter command: L 1 2 6 2
----------------------
|                    |
|xxxxxx              |
|                    |
|                    |
----------------------

enter command: R 14 1 18 3
----------------------
|             xxxxx  |
|             x   x  |
|             xxxxx  |
|                    |
----------------------

enter command: B 10 3 o
...

enter command: Q
```

## Design Overview

A layered design keeps concerns separated and independently testable:

| Layer | Class | Responsibility |
|-------|-------|----------------|
| Model | `Canvas` | Fixed-size grid; 1-based `get`/`set`/`contains`. |
| Service | `CanvasService` | Command logic: create, line, rectangle, bucket-fill; validation. |
| Render | `CanvasRenderer` | Turns a `Canvas` into bordered text lines. |
| CLI | `CanvasCli` | Parses input, dispatches commands, prints output. |

See [DESIGN.md](DESIGN.md) for HLD, LLD, class diagram, and sequence diagrams.

## Special Cases & Decisions

| Scenario | Decision | Reasoning |
|----------|----------|-----------|
| Draw before `C` | Error: *"No canvas exists..."* | Every drawing command needs a canvas. |
| Non-positive canvas size | Rejected | A canvas must have real area. |
| Coordinates outside canvas | Rejected with a clear message | Prevents silent corruption / index errors. |
| Diagonal line (`x1≠x2` and `y1≠y2`) | Rejected | Spec supports only horizontal/vertical lines. |
| Line endpoints in any order | Normalised (min→max) | `L 6 2 1 2` == `L 1 2 6 2`. |
| Rectangle corners in any order | Normalised to top-left/bottom-right | Accepts any two opposite corners; more forgiving. |
| Fill colour not a single char | Rejected | `c` is a single colour character. |
| Fill with the current colour | No-op | Avoids pointless work / infinite loops. |
| Unknown command | Reported, program continues | Robust interactive experience. |
| Non-numeric arguments | Clear *"Invalid x: '...'"* message | Friendly error handling. |
| Re-running the program | Fresh canvas each run | State is in-memory only (no persistence). |

## Assumptions

1. Coordinates and dimensions are integers; coordinates are 1-based.
2. Lines and rectangle edges are drawn with the `x` character (per spec).
3. Bucket fill is 4-directionally connected (up/down/left/right).
4. Colours are single characters; any printable character is allowed.
5. Creating a new canvas discards the previous one.

## Deviations

1. **Rectangle/line corner normalisation** — endpoints may be given in any order;
   they are normalised internally. This is a convenience that never changes the
   drawn shape for correctly ordered input.

## Running Tests

```bash
./gradlew test
```

Tests cover the model, service (all commands + edge cases), the renderer, and an
end-to-end reproduction of the specification's example session.

## Project Structure

```
canvas-project/
├── start.sh                    # Executable launcher
├── README.md                   # This file
├── DESIGN.md                   # HLD, LLD, sequence diagrams
├── build.gradle, settings.gradle
├── gradlew, gradlew.bat, gradle/wrapper/
└── src/
    ├── main/java/com/example/demo/canvas/
    │   ├── model/Canvas.java
    │   ├── service/CanvasService.java
    │   ├── render/CanvasRenderer.java
    │   └── cli/CanvasCli.java
    ├── main/resources/logback.xml
    └── test/java/com/example/demo/canvas/
        ├── model/CanvasTest.java
        ├── service/CanvasServiceTest.java
        └── render/CanvasRendererTest.java
```

## Technology

- Java 21, Gradle (wrapper included)
- SLF4J + Logback for output/logging
- JUnit 5 for tests

Only standard libraries plus a logging framework are used — no library that solves
the drawing problem itself.

