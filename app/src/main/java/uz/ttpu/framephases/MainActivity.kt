package uz.ttpu.framephases

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.Modifier

/** Show one demo at a time: change CURRENT_DEMO and run again. */
private enum class Demo {
    LECTURE_TREE,           // Q4
    PADDING,                // Q5
    OFFSET,                 // Q6
    OFFSET_EXPERIMENT,      // Q6 experiment
    COLOR,                  // Q7
    COLOR_BACKGROUND,       // Q7 second step
    PARALLAX_SLOW,          // Q9
    PARALLAX_FAST,          // Q9
    SCROLL_TOP_NAIVE,       // Q10
    SCROLL_TOP_DERIVED,     // Q10
    SKIP_VALUE,             // Q11 step 1
    SKIP_LAMBDA,            // Q11 step 2
    CYCLIC,                 // Q13
    CYCLIC_FIXED,           // Q13
    STACK_BELOW,            // Q14
}

private val CURRENT_DEMO = Demo.LECTURE_TREE

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MaterialTheme {
                Box(Modifier.fillMaxSize().safeDrawingPadding()) {
                    when (CURRENT_DEMO) {
                        Demo.LECTURE_TREE -> LectureTree()
                        Demo.PADDING -> PaddingDemo()
                        Demo.OFFSET -> OffsetDemo()
                        Demo.OFFSET_EXPERIMENT -> OffsetDemoCompositionRead()
                        Demo.COLOR -> ColorDemo()
                        Demo.COLOR_BACKGROUND -> ColorDemoBackground()
                        Demo.PARALLAX_SLOW -> ParallaxSlow()
                        Demo.PARALLAX_FAST -> ParallaxFast()
                        Demo.SCROLL_TOP_NAIVE -> ScrollToTopNaive()
                        Demo.SCROLL_TOP_DERIVED -> ScrollToTopDerived()
                        Demo.SKIP_VALUE -> ParentValue()
                        Demo.SKIP_LAMBDA -> Parent()
                        Demo.CYCLIC -> CyclicDemo()
                        Demo.CYCLIC_FIXED -> CyclicFixed()
                        Demo.STACK_BELOW -> StackBelowDemo()
                    }
                }
            }
        }
    }
}
