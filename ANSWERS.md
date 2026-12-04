# Jetpack Compose Phases — Answers

Project: **FramePhases** (`uz.ttpu.framephases`). Each hands-on demo is a composable in `app/src/main/java/uz/ttpu/framephases/`;
pick it with `CURRENT_DEMO` in `MainActivity.kt`. Logcat filters: `tag:Phases`, `tag:Parallax`, `tag:Derived`, `tag:Skip`, `tag:Cycle`, `tag:StackBelow`.

> Hands-on numbers (composition counts, pixel heights) depend on the device, its density and how fast you scroll.
> The values below are what to expect; confirm them on your own emulator.

---

## Part 1 — The frame

### Question 1 — The three phases of a frame

**(a)** In order:
1. **Composition** — runs the composable functions and outputs the **UI tree** (layout nodes with their modifiers): *what* to show.
2. **Layout** — measures and places every node of that tree and outputs a **size and an (x, y) position** for each node: *where* to show it.
3. **Drawing** — every node draws itself into a canvas, outputting the **pixels** of the frame: *how* it looks.

**(b)** Layout has two steps: **measurement** (measure children, decide own size) and **placement** (place the children at positions).

**(c)** A `LazyColumn` only composes the items that fit on screen. How many items fit is known only after the list
has received its constraints and measured itself, i.e. during the **layout phase** of the parent. So the children's
composition happens inside the layout phase (subcomposition), which is the exception to the one-way order.
Example: a chat or feed screen (Telegram, Instagram) with thousands of messages — only the ~10 visible rows are composed,
and when you scroll, new rows are composed while laying out. (`BoxWithConstraints` is similar: you choose phone vs tablet UI
from the width you only know during layout.)

**(d)** Because Compose **skips work**. It tracks which state each phase read and only re-runs the phases (and the
restart scopes) whose inputs changed; composables whose parameters are equal and stable are **skipped**, and layout/draw
results are cached on the nodes. So in practice most frames only redo a tiny part of one phase.

### Question 2 — Walk the layout algorithm

Tree: `Row { Image(48×48); Column { Text A(100×20); Text B(80×20) } }`.

**(a)** Order of events (lecture style):
1. Row: measure children →
2. Image: measure → size 48×48
3. Column: measure children →
4. Text A: measure → 100×20
5. Text B: measure → 80×20
6. Column: decide own size → 100×40
7. Column: place children → Text A at (0,0), Text B at (0,20)
8. Row: decide own size → 148×48
9. Row: place children → Image at (0,0), Column at (48,0)

**(b)** Column = **100×40** (widest child, sum of heights). Row = **148×48** (sum of widths 48+100, tallest child 48).
Positions relative to the Row's top-left:

| Node | (x, y) |
|---|---|
| Row | (0, 0) |
| Image | (0, 0) |
| Column | (48, 0) |
| Text A | (48, 0) |
| Text B | (48, 20) |

**(c)** Every node is visited **once** (single-pass measurement), so layout time grows **linearly** with the number of nodes.
The lecture stresses it because it lets Compose handle deep trees efficiently. If every node were measured twice at each level,
the work would double at every level: a tree of depth *d* would cost about **2^d** — exponential, which is what makes
nested layouts slow in some other UI systems.

**(d)** The tree is the output of the **composition** phase. Each node is a layout node that holds its **modifiers**,
its **measure policy** (how it measures and places children), and its **children**; after layout it also holds its
measured size and position.

### Question 3 — State reads and restart scopes

**(a)** Yes, they are equivalent. In both, the state is read **when it is used**, not when it is created: snippet 1 reads it
when `paddingState.value` is evaluated, snippet 2 when the delegated property `padding` is accessed (the delegate's `getValue`
calls `.value`). Both reads happen while the modifier chain is built, i.e. in composition.

**(b)**
- `Text("A")`: `offsetX` is read **inside the `offset { }` lambda**, which runs in the **layout phase (placement step)**.
  When it changes, only placement (and drawing) re-runs; no recomposition.
- `Text("B")`: `offsetX` is read **in the composable body** to compute `offsetPx`, so it is a **composition** read.
  When it changes, the enclosing scope recomposes, then layout and drawing run again.

**(c)** A restart scope is a piece of composable code that Compose can re-execute on its own when a state it read
changes, without re-running everything around it. For a read made directly in the body of a composable, the restart scope
is the **nearest enclosing restartable composable function** (the function itself; note inline ones such as `Column`,
`Row`, `Box` do not create their own scope, so their content belongs to the caller's scope).

---

## Part 2 — Seeing the phases

### Question 4 — The first frame (`Demo.LECTURE_TREE`)

Recorded first-frame log (`tag:Phases`, `Medium_Phone_API_37.0` emulator):

```
LectureTree: composition
Row: layout/measure
Image: layout/measure
Column: layout/measure
Text A: layout/measure
Text B: layout/measure
Row: layout/place
Image: layout/place
Column: layout/place
Text A: layout/place
Text B: layout/place
Row: draw
Image: draw
Column: draw
Text A: draw
Text B: draw
Text A: layout/measure      ← a second, smaller pass right after the first frame
Text B: layout/measure
Text A: layout/place
Text B: layout/place
Row: draw … Text B: draw    (all five drawn again)
```

The **measure** order matches the lecture's trace (parent, then children depth-first: Row, Image, Column, Text A, Text B).
Placement happens after the whole measure pass, again top-down, and drawing follows the same top-down order.
The extra pass that follows re-measures only `Text A` and `Text B`, most likely because the texts are measured again once the window
settles (edge-to-edge insets / font loading arrive just after the first frame), and everything is redrawn. Composition
does not run again.

**Rotation** (recorded: one `LectureTree: composition` followed by the full measure → place → draw sequence): everything runs again — composition, measure, place and draw. Rotation is a configuration change, so the
Activity is destroyed and recreated; a new composition is created from scratch, then laid out for the new screen size and drawn.

### Question 5 — Reading state in the composition phase (`Demo.PADDING`)

Prediction for one tap on *Toggle padding*: all four lines —
`PaddingDemo: composition`, `padding demo: layout/measure`, `padding demo: layout/place`, `padding demo: draw`.

Recorded: exactly these four lines on every tap (checked on two taps). `padding` is read while the modifier chain is built, so the change invalidates
composition; the new padding changes the Text's size, so it is measured and placed again, then drawn.
(You also see the Button redraw for the ripple, which is not logged.)

### Question 6 — Reading state in the layout phase (`Demo.OFFSET`)

Tap *Move* — recorded log for each tap: **only** `offset demo: layout/place`.
- **No** `OffsetDemo: composition` line.
- **No** `layout/measure` line — the size did not change.
- **No** `draw` line either — I expected one, but the content did not change, only its position. Compose draws the
  node into a layer and simply moves the layer, so the draw lambda is not called again. Only placement (where the
  lambda reads `offsetX`) re-ran.

Experiment (`Demo.OFFSET_EXPERIMENT`, read moved above the `Text`) — recorded log per tap:
`OffsetDemo(experiment): composition`, `offset demo: layout/measure`, `offset demo: layout/place`, `offset demo: draw`.
`offsetX` is now read in the body (composition), and the recomposition rebuilds the modifier chain with new lambdas, so
measure and draw run again too. Same picture on screen, all three phases per tap — because **where** the state is read
changed.

### Question 7 — Reading state in the drawing phase (`Demo.COLOR` / `Demo.COLOR_BACKGROUND`)

- Canvas version — recorded per tap: **only** `color demo: draw`. No composition, no layout — `color` is read inside `onDraw`.
- `Box(...).background(color)` version — recorded per tap: `ColorDemo(background): composition`,
  `color demo: layout/measure`, `color demo: layout/place`, `color demo: draw`. `background(Color)` receives the value
  when the modifier is built, so the read moved into composition. (The measure/place lines come from my logging
  helper: `logPhases` is a `Modifier.layout { }` whose lambda is recreated on recomposition, so Compose re-measures that
  node. A plain `background` change on its own needs only composition + draw.)

Lesson: the state is **stored** in the same place in both versions (`remember` in `ColorDemo`); what decides which phases
run is **where it is read**. Where a state is created has little bearing on the phases.

### Question 8 — Which phase re-runs?

| | Read in | Composition | Layout | Drawing |
|---|---|---|---|---|
| (a) `Modifier.padding(p)` | composition | runs | runs (size/position changed) | runs |
| (b) `Modifier.offset { IntOffset(p, 0) }` | layout (placement) | skipped | runs (placement only) | runs (position changed) |
| (c) `Modifier.offset(p)` (Dp overload) | composition | runs | runs (position changed) | runs |
| (d) `Canvas { drawRect(c) }` | drawing | skipped | skipped | runs |
| (e) `Layout(content) { … uses s }` | layout (measure) | skipped | runs (measure + place) | only if size or position changed |
| (f) `Modifier.drawWithContent { uses c }` | drawing | skipped | skipped | runs |

For a value that changes **every frame of an animation**, use a deferred read: **(b)** for movement (offset lambda) or
**(d)/(f)** for purely visual values such as color/alpha. They skip composition (and, for (d)/(f), layout too), so each
frame only does the minimum work; (a)/(c) would recompose the whole scope every frame.

---

## Part 3 — Optimizing state reads

### Question 9 — Parallax (`Demo.PARALLAX_SLOW` / `Demo.PARALLAX_FAST`)

Recorded with six identical swipes (`adb shell input swipe`, 300 px over 0.7 s each):
- **Slow:** the counter climbed to **`slow: composition #42`** — about once per frame while the list moves.
- **Fast:** only **`fast: composition #1`**; scrolling did not recompose at all.

One sentence: the slow version reads `firstVisibleItemScrollOffset` in composition, so every scroll event triggers
**composition, measure, layout and draw**; the fast version reads it inside `offset { }`, so each event triggers only
**placement (layout) and draw**. (Layout Inspector's recomposition counts should show the same; I measured with the log counter instead of the
Android Studio GUI.)

### Question 10 — derivedStateOf (`Demo.SCROLL_TOP_NAIVE` / `Demo.SCROLL_TOP_DERIVED`)

Recorded with eight identical swipes (about one item per swipe):
- **Naive:** **9** compositions (`naive: composition #9`) — the initial one plus one for every change of `firstVisibleItemIndex`.
  Scrolling through 30 items would give about 30.
- **derivedStateOf:** **2** (`derived: composition #2`) — the initial one and the one when `showButton` flipped to
  `true` (a third would come when it flips back).

Why so large: the naive version reads `firstVisibleItemIndex` itself in composition, so it is invalidated every time the
index changes, even though the Boolean result stays `true`. `derivedStateOf` reads the index *inside* the derived state and
notifies readers **only when the computed Boolean changes**, so recompositions drop from "once per item" to "once per flip".
The *Top* button now works: `scope.launch { listState.animateScrollToItem(0) }` with `rememberCoroutineScope()`.

### Question 11 — Skipping and deferred reads (`Demo.SKIP_VALUE` / `Demo.SKIP_LAMBDA`)

Recorded after 3 taps on *Add* (log lines counted after the first frame):

| After 3 taps (plus the initial composition) | Parent | Child | Sibling |
|---|---|---|---|
| (1) `Child(count: Int)` | 1 + 3 | 1 + 3 | 1 (skipped) |
| (2) `Child(count: () -> Int)` | 1 (no recomposition) | 1 + 3 | 1 (skipped) |

**(3)** In version 1 `count` is read in `Parent`'s body, so `Parent` is the restart scope of the read and recomposes;
`Child` recomposes because its parameter changed, `Sibling` is skipped. In version 2 the state is read inside `Child`
(by calling the lambda), so the read is recorded in **`Child`'s restart scope** — only `Child` is re-executed, while `Parent`
read nothing that changed and passes the same lambda instance, so it is not invalidated.

---

## Part 4 — Cyclic phase dependency

### Question 12 — Two frames for one layout (image = 360 px)

| | Frame 1 | Frame 2 |
|---|---|---|
| `imageHeightPx` read in composition | 0 | 360 |
| Text top padding | 0 dp | 360 px converted to dp |
| `onSizeChanged` in layout | fires with 360, writes `imageHeightPx = 360` | size unchanged (360) → not called again |
| Recomposition scheduled? | **yes** (the state changed) | no |
| What is drawn | the text **overlaps** the top of the image (wrong) | the text sits **below** the image (correct) |

**(a)** `toDp()` converts a value measured in pixels during **layout** into a dp value fed into **composition** — the data
is flowing backwards, from a later phase into an earlier one.
**(b)** The pattern: **(1)** read a layout result (size/position) during layout → **(2)** write it into state →
**(3)** read that state in composition to change the layout. That loop needs an extra frame every time.
**(c)** It breaks the **unidirectional flow of the phases** and the **single source of truth** for layout: positions should be
decided by the parent's layout in one pass, not patched afterwards through state.

### Question 13 — Reproduce and fix (`Demo.CYCLIC` / `Demo.CYCLIC_FIXED`)

`CyclicDemo` log, recorded (emulator at 420 dpi = density 2.625, so 120 dp = 315 px):
```
composition #1: imageHeightPx=0
onSizeChanged: height=315
composition #2: imageHeightPx=315
```
Two compositions: the first with 0 (text drawn over the box), the second with the measured height.

`CyclicFixed` log, recorded: `fixed: composition #1` — one composition, and the text is in the right place on the very first frame.

In the fixed version the **`Column`** is the single source of truth: its layout measures the box and the text and places the
text below the box in the same layout pass, with no state in between.

### Question 14 — A custom layout (`Demo.STACK_BELOW`)

`StackBelow` is implemented in `CyclicDemos.kt`: each child is measured once with loose constraints, the width is the widest
child, the height is the sum of heights plus `spacing` between children, and children are placed one below the other.

Recorded log (`tag:StackBelow`) for `StackBelowDemo`, which has three children (the box, the text, `Text("A third child")`):
```
measure child
measure child
measure child
place children
```
Each child is measured **exactly once** before the single `place children` — the "one pass" rule (Compose even throws if you
measure the same child twice). With two children there are two `measure child` lines: the work grows linearly with the
number of children.
