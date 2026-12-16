@file:Suppress("INVISIBLE_REFERENCE")

package org.jetbrains.kotlinx.kandy.letsplot.layers.builders.aes

import org.jetbrains.kotlinx.dataframe.api.dataFrameOf
import org.jetbrains.kotlinx.dataframe.api.toColumn
import org.jetbrains.kotlinx.kandy.dsl.internal.dataframe.DataFramePlotBuilder
import org.jetbrains.kotlinx.kandy.dsl.plot
import org.jetbrains.kotlinx.kandy.letsplot.feature.CoordinatesTransformation
import org.jetbrains.kotlinx.kandy.letsplot.feature.Position
import org.jetbrains.kotlinx.kandy.letsplot.feature.coordinatesTransformation
import org.jetbrains.kotlinx.kandy.letsplot.feature.position
import org.jetbrains.kotlinx.kandy.letsplot.feature.reversed
import org.jetbrains.kotlinx.kandy.letsplot.layers.bars
import org.jetbrains.kotlinx.kandy.letsplot.layers.barsH
import org.jetbrains.kotlinx.kandy.letsplot.layers.builders.BarsBuilder
import org.jetbrains.kotlinx.kandy.letsplot.layers.builders.BoxesBuilder
import org.jetbrains.kotlinx.kandy.letsplot.layers.builders.HLineBuilder
import org.jetbrains.kotlinx.kandy.letsplot.layers.builders.PieBuilder
import org.jetbrains.kotlinx.kandy.letsplot.layers.builders.PointsBuilder
import org.jetbrains.kotlinx.kandy.letsplot.layers.builders.StepBuilder
import org.jetbrains.kotlinx.kandy.letsplot.layers.builders.TextBuilder
import org.jetbrains.kotlinx.kandy.letsplot.layers.builders.TilesBuilder
import org.jetbrains.kotlinx.kandy.letsplot.layers.points
import org.jetbrains.kotlinx.kandy.letsplot.scales.guide.model.limits
import org.jetbrains.kotlinx.kandy.letsplot.settings.LineType
import org.jetbrains.kotlinx.kandy.letsplot.settings.Symbol
import org.jetbrains.kotlinx.kandy.letsplot.settings.font.FontFace
import org.jetbrains.kotlinx.kandy.letsplot.settings.font.FontFamily
import org.jetbrains.kotlinx.kandy.util.color.Color
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * Checks that DSL property getters return the value that was set,
 * instead of a dummy value (https://github.com/Kotlin/kandy/issues/412).
 */
@Suppress("INVISIBLE_MEMBER")
class PropertyGettersTest {
    private val df = dataFrameOf(
        listOf(1.0, 2.0).toColumn("x"),
        listOf(3.0, 4.0).toColumn("y"),
    )
    private val parentBuilder = DataFramePlotBuilder(df)

    @Test
    fun `unset properties return null`() {
        val builder = PointsBuilder(parentBuilder)
        assertNull(builder.alpha)
        assertNull(builder.color)
        assertNull(builder.fillColor)
        assertNull(builder.size)
        assertNull(builder.symbol)
        assertNull(builder.stroke)
    }

    @Test
    fun `points properties return set values`() {
        val builder = PointsBuilder(parentBuilder).apply {
            alpha = 0.4
            color = Color.RED
            fillColor = Color.BLUE
            size = 3.5
            symbol = Symbol.CIRCLE_OPEN
            stroke = 1.5
        }
        assertEquals(0.4, builder.alpha)
        assertEquals(Color.RED, builder.color)
        assertEquals(Color.BLUE, builder.fillColor)
        assertEquals(3.5, builder.size)
        assertEquals(Symbol.CIRCLE_OPEN, builder.symbol)
        assertEquals(1.5, builder.stroke)
    }

    @Test
    fun `property can be reassigned and reset to null`() {
        val builder = PointsBuilder(parentBuilder)
        builder.alpha = 0.2
        builder.alpha = 0.7
        assertEquals(0.7, builder.alpha)
        builder.alpha = null
        assertNull(builder.alpha)
    }

    @Test
    fun `bars and boxes properties return set values`() {
        val bars = BarsBuilder(parentBuilder).apply { width = 0.8 }
        assertEquals(0.8, bars.width)

        val boxes = BoxesBuilder(parentBuilder).apply {
            fatten = 2.0
            whiskerWidth = 0.3
        }
        assertEquals(2.0, boxes.fatten)
        assertEquals(0.3, boxes.whiskerWidth)
    }

    @Test
    fun `line properties return set values`() {
        val step = StepBuilder(parentBuilder).apply { lineType = LineType.DASHED }
        assertEquals(LineType.DASHED, step.lineType)

        val hLine = HLineBuilder(parentBuilder).apply {
            type = LineType.DOTTED
            width = 2.5
        }
        assertEquals(LineType.DOTTED, hLine.type)
        assertEquals(2.5, hLine.width)
    }

    @Test
    fun `tiles height returns set value`() {
        val tiles = TilesBuilder(parentBuilder).apply { height = 0.6 }
        assertEquals(0.6, tiles.height)
    }

    @Test
    fun `pie properties return set values`() {
        val pie = PieBuilder(parentBuilder).apply {
            hole = 0.5
            stroke = 1.2
            strokeColor = Color.RED
            spacerColor = Color.BLUE
            spacerWidth = 2.0
        }
        assertEquals(0.5, pie.hole)
        assertEquals(1.2, pie.stroke)
        assertEquals(Color.RED, pie.strokeColor)
        assertEquals(Color.BLUE, pie.spacerColor)
        assertEquals(2.0, pie.spacerWidth)
    }

    @Test
    fun `text and font properties return set values`() {
        val text = TextBuilder(parentBuilder).apply {
            label = "hello"
            font.face = FontFace.BOLD
            font.family = FontFamily.MONO
            font.size = 12.0
        }
        assertEquals("hello", text.label)
        assertEquals(FontFace.BOLD, text.font.face)
        assertEquals(FontFamily.MONO, text.font.family)
        assertEquals(12.0, text.font.size)
    }

    @Test
    fun `position returns set value and defaults`() {
        plot {
            points {
                x(listOf(1.0))
                y(listOf(1.0))
                assertEquals(Position.identity(), position)
                position = Position.stack()
                assertEquals(Position.stack(), position)
            }
            bars {
                x(listOf(1.0))
                y(listOf(1.0))
                // bars use dodge by default
                assertEquals(Position.dodge(), position)
            }
        }
    }

    @Test
    fun `reversed returns set value and defaults`() {
        plot {
            bars {
                x(listOf(1.0))
                y(listOf(1.0))
                assertFalse(reversed)
                reversed = true
                assertTrue(reversed)
            }
            barsH {
                x(listOf(1.0))
                y(listOf(1.0))
                // horizontal bars are reversed by default
                assertTrue(reversed)
            }
        }
    }

    @Test
    fun `coordinates transformation returns set value`() {
        plot {
            points {
                x(listOf(1.0))
                y(listOf(1.0))
            }
            assertNull(coordinatesTransformation)
            coordinatesTransformation = CoordinatesTransformation.cartesianFlipped()
            assertEquals(CoordinatesTransformation.cartesianFlipped(), coordinatesTransformation)
        }
    }

    @Test
    fun `axis limits return set range`() {
        plot {
            points {
                y(listOf(1.0))
                x(listOf(1.0)) {
                    assertNull(axis.limits)
                    axis.limits = 0.0..5.0
                    val limits = axis.limits
                    assertEquals(0.0, limits?.start)
                    assertEquals(5.0, limits?.endInclusive)
                }
            }
        }
    }
}
