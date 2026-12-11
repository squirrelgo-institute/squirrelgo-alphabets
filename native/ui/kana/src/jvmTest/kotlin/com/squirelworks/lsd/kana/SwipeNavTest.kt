
package com.squirelworks.lsd.kana

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipe
import androidx.compose.ui.test.v2.runComposeUiTest
import kotlin.test.Test
import kotlin.test.assertEquals

class SwipeNavStepTest {
    @Test
    fun swipeLeftIsPreviousAndSwipeRightIsNext() {
        assertEquals(-1, swipeNavStep(-200f, 100f))
        assertEquals(1, swipeNavStep(200f, 100f))
        assertEquals(0, swipeNavStep(40f, 100f))
        assertEquals(0, swipeNavStep(-40f, 100f))
    }
}

class SwipeNavUiTest {
    private val scripts = parseKanaScripts(java.io.File("../../build/generated-alphabets/alphabets.json").readText())
    private val strokes = parseKanaStrokes(java.io.File("../../build/generated-alphabets/alphabets-strokes.json").readText())

    @OptIn(ExperimentalTestApi::class)
    private fun androidx.compose.ui.test.ComposeUiTest.openFirstDetail() {
        setContent { KanaApp(title = "SquirrelGo Alphabets", scripts = scripts, strokes = strokes, dark = false) }
        waitForIdle()
        onAllNodesWithText("Latin")[0].performClick()
        waitForIdle()
        onNodeWithText("Vowels").performClick()
        waitForIdle()
        onAllNodesWithText("a", substring = false)[0].performClick()
        waitForIdle()
        onNodeWithText("a as in father", substring = false).assertExists("a detail")
    }

    @OptIn(ExperimentalTestApi::class)
    @Test
    fun detailScreenSwipesLeftToPreviousAndRightToNext() = runComposeUiTest {
        openFirstDetail()

        // Swipe right: forward to the next letter (a -> e).
        onRoot().performTouchInput { swipe(Offset(width * 0.6f, height * 0.6f), Offset(width * 0.9f, height * 0.6f), 300) }
        waitForIdle()
        onNodeWithText("e as in bed, or the start of hey", substring = false).assertExists("e detail")

        // Swipe right again: e -> i.
        onRoot().performTouchInput { swipe(Offset(width * 0.6f, height * 0.6f), Offset(width * 0.9f, height * 0.6f), 300) }
        waitForIdle()
        onNodeWithText("ee as in see", substring = false).assertExists("i detail")

        // Swipe left: back to the previous letter (i -> e).
        onRoot().performTouchInput { swipe(Offset(width * 0.9f, height * 0.6f), Offset(width * 0.6f, height * 0.6f), 300) }
        waitForIdle()
        onNodeWithText("e as in bed, or the start of hey", substring = false).assertExists("e detail")
    }

    @OptIn(ExperimentalTestApi::class)
    @Test
    fun writeScreenSwipesTheSameWay() = runComposeUiTest {
        openFirstDetail()
        onNodeWithText("Write it").performScrollTo().performClick()
        waitForIdle()
        onNodeWithText("Write a").assertIsDisplayed()
        // Swipe below the pad, near the top, so the pad's drawing does not take it.
        // Latin letters are written in two parts (capital, then small), and Next moves
        // one part at a time, so it takes two swipes to reach the next letter.
        // Swipe right twice: forward to the next letter.
        repeat(2) {
            onRoot().performTouchInput { swipe(Offset(width * 0.25f, height * 0.12f), Offset(width * 0.75f, height * 0.12f), 300) }
            waitForIdle()
        }
        onNodeWithText("Latin · 2 of 6").assertIsDisplayed()

        // Swipe left twice: back to the previous letter.
        repeat(2) {
            onRoot().performTouchInput { swipe(Offset(width * 0.75f, height * 0.12f), Offset(width * 0.25f, height * 0.12f), 300) }
            waitForIdle()
        }
        onNodeWithText("Latin · 1 of 6").assertIsDisplayed()
    }

    @OptIn(ExperimentalTestApi::class)
    @Test
    fun drawingOnTheWritePadDoesNotNavigate() = runComposeUiTest {
        openFirstDetail()
        onNodeWithText("Write it").performScrollTo().performClick()
        waitForIdle()
        onNodeWithText("Write a").assertIsDisplayed()

        // A long horizontal stroke on the pad is handwriting, not a swipe.
        onRoot().performTouchInput { swipe(Offset(width * 0.3f, height * 0.5f), Offset(width * 0.8f, height * 0.5f), 300) }
        waitForIdle()
        onNodeWithText("Write a").assertIsDisplayed()
        onAllNodesWithText("Write e").assertCountEquals(0)
    }
}
