# FramePhases — Jetpack Compose Phases practice class

Practice project for Lecture 5 (Composition, Layout and Drawing).
Package `uz.ttpu.framephases`, Kotlin, Jetpack Compose, Material 3, min SDK 24.

- **Answers to all 14 questions:** [ANSWERS.md](ANSWERS.md)
- **Demos:** change `CURRENT_DEMO` in `MainActivity.kt`, run, and filter Logcat by the tag shown below.

| Question | Demo | Composable(s) | File | Logcat tag |
|---|---|---|---|---|
| 4 | `LECTURE_TREE` | `LectureTree` | `LectureTree.kt` | `Phases` |
| 5 | `PADDING` | `PaddingDemo` | `StateReadDemos.kt` | `Phases` |
| 6 | `OFFSET`, `OFFSET_EXPERIMENT` | `OffsetDemo`, `OffsetDemoCompositionRead` | `StateReadDemos.kt` | `Phases` |
| 7 | `COLOR`, `COLOR_BACKGROUND` | `ColorDemo`, `ColorDemoBackground` | `StateReadDemos.kt` | `Phases` |
| 9 | `PARALLAX_SLOW`, `PARALLAX_FAST` | `ParallaxSlow`, `ParallaxFast` | `OptimizationDemos.kt` | `Parallax` |
| 10 | `SCROLL_TOP_NAIVE`, `SCROLL_TOP_DERIVED` | `ScrollToTopNaive`, `ScrollToTopDerived` | `OptimizationDemos.kt` | `Derived` |
| 11 | `SKIP_VALUE`, `SKIP_LAMBDA` | `ParentValue`/`ChildValue`, `Parent`/`Child`/`Sibling` | `OptimizationDemos.kt` | `Skip` |
| 13 | `CYCLIC`, `CYCLIC_FIXED` | `CyclicDemo`, `CyclicFixed` | `CyclicDemos.kt` | `Cycle` |
| 14 | `STACK_BELOW` | `StackBelow`, `StackBelowDemo` | `CyclicDemos.kt` | `StackBelow` |

`PhaseLog.kt` holds the `Modifier.logPhases(name)` helper that logs measure, place and draw.
The logs in composable bodies are for the experiment only; real apps keep side effects in the effect APIs.
