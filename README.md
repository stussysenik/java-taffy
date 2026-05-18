# Java Taffy

A high-performance UI layout library ported to Java from the Rust [Taffy](https://github.com/DioxusLabs/taffy) crate.

## Reference

- **Upstream:** [DioxusLabs/taffy](https://github.com/DioxusLabs/taffy) — the original Rust implementation implementing CSS Block, Flexbox, and CSS Grid layout
- **Tracked fork:** [stussysenik/taffy](https://github.com/stussysenik/taffy)

This Java port implements the **Flexbox** layout algorithm via the high-level `TaffyTree` API. Grid and Block layout support is planned.

## Architecture

```
com.taffy
├── geometry/     Size, Point, Rect, Line — 2D primitives
├── style/        Dimension, Style, alignment/display enums
├── layout/       Layout (final positions), LayoutOutput (intermediate)
├── tree/         TaffyTree, NodeId, TaffyError — high-level API
└── compute/      FlexboxLayout — the layout algorithm
```

Each node in the tree has:
- A `Style` (input) — CSS-style properties: size, margin, padding, flex direction, grow/shrink, alignment
- A `Layout` (output) — position (x/y), size (w/h), margins, borders, padding

## Usage

```java
var tree = new TaffyTree();

var child = tree.newLeaf(new Style()
    .size(Dimension.percent(0.5f), Dimension.AUTO));

var root = tree.newWithChildren(
    new Style()
        .size(Dimension.length(100), Dimension.length(100))
        .justifyContent(JustifyContent.CENTER),
    child
);

tree.computeLayout(root, new Size<>(
    AvailableSpace.definite(100),
    AvailableSpace.definite(100)
));

Layout childLayout = tree.layout(child);
System.out.println(childLayout.size); // Size{width=50.0, height=100.0}
```

## Column layout with flex-grow

```java
var tree = new TaffyTree();

var header = tree.newLeaf(new Style()
    .size(Dimension.length(800), Dimension.length(100)));

var body = tree.newLeaf(new Style()
    .size(Dimension.length(800), Dimension.AUTO)
    .flexGrow(1.0f));

var root = tree.newWithChildren(
    new Style()
        .flexDirection(FlexDirection.COLUMN)
        .size(Dimension.length(800), Dimension.length(600)),
    header, body
);

tree.computeLayout(root, new Size<>(AvailableSpace.MAX_CONTENT, AvailableSpace.MAX_CONTENT));

// header: 800x100, body: 800x500, root: 800x600
```

## Build & Test

```bash
mvn test
```

Requires **Java 17+** and **Maven 3.9+**.
