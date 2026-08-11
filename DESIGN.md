# Canvas Drawing Program - Design Documentation

## Table of Contents
1. [Design Patterns & DSA](#design-patterns--dsa)
2. [High-Level Design (HLD)](#high-level-design-hld)
3. [Low-Level Design (LLD)](#low-level-design-lld)
4. [Sequence Diagrams](#sequence-diagrams)

---

## Design Patterns & DSA

### Design Patterns

| Pattern | Where | Purpose |
|---------|-------|---------|
| Layered Architecture | Whole app | Separate CLI, business logic, model, rendering |
| Command dispatch | `CanvasCli.processCommand` | Map each token (C/L/R/B/Q) to a handler |
| Service / Facade | `CanvasService` | Single entry point for drawing operations |
| Strategy-ready renderer | `CanvasRenderer` | Rendering isolated behind a static utility; easy to swap for a UI later |
| Null Object (via Optional) | `getCanvas()` | Avoids null checks for "no canvas yet" |

### Data Structures & Algorithms

| Concern | Choice | Complexity |
|---------|--------|-----------|
| Pixel storage | `char[][]` (row-major, `[y][x]`) | O(1) get/set, O(w·h) space |
| Line drawing | Linear scan over one axis | O(len) |
| Rectangle | Four line draws | O(perimeter) |
| Bucket fill | Iterative flood fill (explicit stack, 4-connected) | O(w·h) time, O(w·h) worst-case stack |

An **iterative** flood fill (explicit `ArrayDeque` stack) is used instead of recursion
to avoid `StackOverflowError` on large canvases.

---

## High-Level Design (HLD)

```
┌───────────────────────────────────────────────────────────┐
│                     Canvas Program                         │
├───────────────────────────────────────────────────────────┤
│  ┌───────────────┐   reads/writes                          │
│  │   CanvasCli   │  ── parses commands, prints frames      │
│  └──────┬────────┘                                         │
│         │ calls                                            │
│         ▼                                                  │
│  ┌───────────────┐   applies drawing ops                   │
│  │ CanvasService │  ── validation + algorithms             │
│  └──────┬────────┘                                         │
│         │ mutates                     renders              │
│         ▼                               ▲                  │
│  ┌───────────────┐              ┌───────┴────────┐         │
│  │    Canvas     │─────────────▶│ CanvasRenderer │         │
│  │  (char grid)  │   read cells └────────────────┘         │
│  └───────────────┘                                         │
└───────────────────────────────────────────────────────────┘
```

### Responsibilities

| Component | Responsibility |
|-----------|----------------|
| `CanvasCli` | Read a line, tokenize, dispatch to a handler, print rendered output and errors. |
| `CanvasService` | Own the current canvas; validate inputs; implement C/L/R/B. |
| `Canvas` | Store the grid; provide safe 1-based `get`/`set`/`contains`. |
| `CanvasRenderer` | Convert a canvas into bordered text lines. |

### Non-Functional

| Requirement | Approach |
|-------------|----------|
| Clean start each run | In-memory state only; nothing persisted. |
| Robustness | All command errors caught in the CLI loop; program keeps running. |
| Testability | Logic lives in `Canvas`/`CanvasService`/`CanvasRenderer`, all pure and unit-tested. |
| Output routing | SLF4J + Logback; user output to console, debug to file. |

---

## Low-Level Design (LLD)

### Class Diagram

```
┌─────────────────────────────────────────────┐
│                 CanvasCli                    │
├─────────────────────────────────────────────┤
│ - service: CanvasService                     │
│ - scanner: Scanner                           │
│ - running: boolean                           │
├─────────────────────────────────────────────┤
│ + start(): void                              │
│ - processCommand(String): void               │
│ - handleCreate/Line/Rectangle/Fill/Quit(..)  │
│ - renderCurrent(): void                      │
│ - parseInt(String, String): int              │
│ + main(String[]): void                       │
└──────────────┬──────────────────────────────┘
               │ uses
               ▼
┌─────────────────────────────────────────────┐
│               CanvasService                  │
├─────────────────────────────────────────────┤
│ - canvas: Canvas                             │
│ - LINE_COLOUR = 'x'                          │
├─────────────────────────────────────────────┤
│ + createCanvas(int,int): Canvas              │
│ + getCanvas(): Optional<Canvas>              │
│ + drawLine(int,int,int,int): Canvas          │
│ + drawRectangle(int,int,int,int): Canvas     │
│ + bucketFill(int,int,char): Canvas           │
│ - requireCanvas(): Canvas                    │
│ - requireInside(Canvas,int,int): void        │
└──────────────┬───────────────────┬───────────┘
               │ mutates           │ renders (CLI)
               ▼                   ▼
┌───────────────────────┐   ┌──────────────────────────┐
│        Canvas         │   │      CanvasRenderer       │
├───────────────────────┤   ├──────────────────────────┤
│ - width, height: int  │   │ + render(Canvas):         │
│ - pixels: char[][]    │   │       List<String>        │
│ + BLANK = ' '         │   │ (static utility)          │
├───────────────────────┤   └──────────────────────────┘
│ + getWidth/Height()   │
│ + contains(int,int)   │
│ + get(int,int): char  │
│ + set(int,int,char)   │
└───────────────────────┘
```

### Key Algorithms

#### Line (horizontal/vertical)
```
drawLine(x1,y1,x2,y2):
    require canvas; require both points inside
    if x1 != x2 and y1 != y2: reject (diagonal)
    if x1 == x2:  for y in [min(y1,y2)..max(y1,y2)]: set(x1, y, 'x')
    else:         for x in [min(x1,x2)..max(x1,x2)]: set(x, y1, 'x')
```

#### Rectangle
```
drawRectangle(x1,y1,x2,y2):
    normalise to left/right/top/bottom
    drawLine(left,  top,    right, top)      # top
    drawLine(left,  bottom, right, bottom)   # bottom
    drawLine(left,  top,    left,  bottom)   # left
    drawLine(right, top,    right, bottom)   # right
```

#### Bucket Fill (iterative flood fill)
```
bucketFill(x,y,colour):
    require canvas; require (x,y) inside
    target = get(x,y)
    if target == colour: return           # no-op
    stack = [(x,y)]
    while stack not empty:
        (px,py) = stack.pop()
        if not contains(px,py) or get(px,py) != target: continue
        set(px,py,colour)
        push (px+1,py), (px-1,py), (px,py+1), (px,py-1)
```

---

## Sequence Diagrams

### Create canvas (`C w h`)

```
User        CanvasCli        CanvasService        Canvas        CanvasRenderer
 │              │                  │                 │                │
 │ C 20 4       │                  │                 │                │
 │─────────────▶│                  │                 │                │
 │              │ createCanvas(20,4)                 │                │
 │              │─────────────────▶│                 │                │
 │              │                  │ new Canvas(20,4)│                │
 │              │                  │────────────────▶│                │
 │              │                  │◀────────────────│                │
 │              │ getCanvas()      │                 │                │
 │              │─────────────────▶│                 │                │
 │              │  render(canvas)  │                 │                │
 │              │───────────────────────────────────────────────────▶│
 │              │◀───────────────────────────────────────────────────│
 │  frame lines │                  │                 │                │
 │◀─────────────│                  │                 │                │
```

### Draw line (`L x1 y1 x2 y2`)

```
User        CanvasCli        CanvasService        Canvas
 │ L 1 2 6 2     │                 │                 │
 │──────────────▶│                 │                 │
 │               │ drawLine(1,2,6,2)                 │
 │               │────────────────▶│                 │
 │               │        require inside (both)      │
 │               │        [horizontal: y1==y2]       │
 │               │            set(x,2,'x') x=1..6     │
 │               │────────────────────────────────▶ │
 │               │◀──────────────── canvas ─────────│
 │  render + print                                   │
 │◀──────────────│                                   │
```

### Bucket fill (`B x y c`)

```
User        CanvasCli        CanvasService              Canvas
 │ B 10 3 o      │                 │                      │
 │──────────────▶│                 │                      │
 │               │ bucketFill(10,3,'o')                   │
 │               │────────────────▶│                      │
 │               │      target = get(10,3)                │
 │               │      stack-based flood fill:           │
 │               │        pop, check colour, set,         │
 │               │        push 4 neighbours               │
 │               │──────────────── set(...) x N ────────▶ │
 │               │◀──────────────── canvas ──────────────│
 │  render + print                                        │
 │◀──────────────│                                        │
```

### Error handling (invalid command)

```
User        CanvasCli        CanvasService
 │ L 1 1 3 3     │                 │
 │──────────────▶│                 │
 │               │ drawLine(1,1,3,3)
 │               │────────────────▶│
 │               │  throws IllegalArgumentException
 │               │◀────────────────│
 │  "Error: Only horizontal or vertical lines are supported"
 │◀──────────────│   (loop continues)
```

---

## Summary

The design cleanly separates parsing (CLI), rules/algorithms (service), state (model),
and presentation (renderer). Each piece is small, pure where possible, and covered by
tests — including a full reproduction of the specification's example session.

