package com.ratchet.app.ui.components

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

/**
 * Single custom vector icon set for Ratchet.
 * Uniform 2dp stroke weight on a 24x24 viewport. Sharp/square industrial geometry.
 */
object RatchetIcons {
    private fun strokeIcon(name: String, block: ImageVector.Builder.() -> Unit): ImageVector =
        ImageVector.Builder(
            name = name,
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply(block).build()

    private fun ImageVector.Builder.strokePath(d: String) {
        path(
            fill = null,
            stroke = SolidColor(Color.Black),
            strokeLineWidth = 2f,
            strokeLineCap = StrokeCap.Square,
            strokeLineJoin = StrokeJoin.Miter,
            pathFillType = PathFillType.NonZero
        ) {
            // Simple parser-free builder helper not used directly; see individual icons below
        }
    }

    val Check: ImageVector by lazy {
        strokeIcon("RatchetCheck") {
            path(stroke = SolidColor(Color.Black), strokeLineWidth = 2f, strokeLineCap = StrokeCap.Square, strokeLineJoin = StrokeJoin.Miter) {
                moveTo(5f, 12.5f)
                lineTo(10f, 17.5f)
                lineTo(19f, 7f)
            }
        }
    }

    val Plus: ImageVector by lazy {
        strokeIcon("RatchetPlus") {
            path(stroke = SolidColor(Color.Black), strokeLineWidth = 2f, strokeLineCap = StrokeCap.Square) {
                moveTo(12f, 5f); lineTo(12f, 19f)
                moveTo(5f, 12f); lineTo(19f, 12f)
            }
        }
    }

    val Close: ImageVector by lazy {
        strokeIcon("RatchetClose") {
            path(stroke = SolidColor(Color.Black), strokeLineWidth = 2f, strokeLineCap = StrokeCap.Square) {
                moveTo(6f, 6f); lineTo(18f, 18f)
                moveTo(18f, 6f); lineTo(6f, 18f)
            }
        }
    }

    val Today: ImageVector by lazy {
        strokeIcon("RatchetToday") {
            path(stroke = SolidColor(Color.Black), strokeLineWidth = 2f, strokeLineJoin = StrokeJoin.Miter) {
                moveTo(4f, 6f); lineTo(20f, 6f); lineTo(20f, 20f); lineTo(4f, 20f); close()
                moveTo(4f, 10f); lineTo(20f, 10f)
                moveTo(8f, 3f); lineTo(8f, 6f)
                moveTo(16f, 3f); lineTo(16f, 6f)
                moveTo(9f, 15f); lineTo(11.5f, 17f); lineTo(15.5f, 13f)
            }
        }
    }

    val Tasks: ImageVector by lazy {
        strokeIcon("RatchetTasks") {
            path(stroke = SolidColor(Color.Black), strokeLineWidth = 2f, strokeLineCap = StrokeCap.Square) {
                moveTo(4f, 7f); lineTo(6f, 9f); lineTo(9f, 5f)
                moveTo(12f, 7f); lineTo(20f, 7f)
                moveTo(4f, 13f); lineTo(8f, 13f)
                moveTo(12f, 13f); lineTo(20f, 13f)
                moveTo(4f, 19f); lineTo(8f, 19f)
                moveTo(12f, 19f); lineTo(20f, 19f)
            }
        }
    }

    val Habits: ImageVector by lazy {
        strokeIcon("RatchetHabits") {
            path(stroke = SolidColor(Color.Black), strokeLineWidth = 2f, strokeLineJoin = StrokeJoin.Miter) {
                moveTo(4f, 14f); lineTo(8f, 14f); lineTo(8f, 20f); lineTo(4f, 20f); close()
                moveTo(10f, 9f); lineTo(14f, 9f); lineTo(14f, 20f); lineTo(10f, 20f); close()
                moveTo(16f, 4f); lineTo(20f, 4f); lineTo(20f, 20f); lineTo(16f, 20f); close()
            }
        }
    }

    val Calendar: ImageVector by lazy {
        strokeIcon("RatchetCalendar") {
            path(stroke = SolidColor(Color.Black), strokeLineWidth = 2f, strokeLineJoin = StrokeJoin.Miter) {
                moveTo(4f, 5f); lineTo(20f, 5f); lineTo(20f, 20f); lineTo(4f, 20f); close()
                moveTo(4f, 10f); lineTo(20f, 10f)
                moveTo(9f, 14f); lineTo(10f, 14f)
                moveTo(14f, 14f); lineTo(15f, 14f)
                moveTo(9f, 17f); lineTo(10f, 17f)
            }
        }
    }

    val Settings: ImageVector by lazy {
        strokeIcon("RatchetSettings") {
            path(stroke = SolidColor(Color.Black), strokeLineWidth = 2f, strokeLineCap = StrokeCap.Square) {
                moveTo(4f, 7f); lineTo(20f, 7f)
                moveTo(4f, 12f); lineTo(20f, 12f)
                moveTo(4f, 17f); lineTo(20f, 17f)
                moveTo(9f, 5f); lineTo(9f, 9f)
                moveTo(15f, 10f); lineTo(15f, 14f)
                moveTo(11f, 15f); lineTo(11f, 19f)
            }
        }
    }

    val Timer: ImageVector by lazy {
        strokeIcon("RatchetTimer") {
            path(stroke = SolidColor(Color.Black), strokeLineWidth = 2f, strokeLineCap = StrokeCap.Square, strokeLineJoin = StrokeJoin.Miter) {
                moveTo(9f, 3f); lineTo(15f, 3f)
                moveTo(12f, 3f); lineTo(12f, 6f)
                moveTo(5f, 6f); lineTo(19f, 6f); lineTo(19f, 20f); lineTo(5f, 20f); close()
                moveTo(12f, 13f); lineTo(12f, 9f)
                moveTo(12f, 13f); lineTo(15.5f, 13f)
            }
        }
    }

    val Warning: ImageVector by lazy {
        strokeIcon("RatchetWarning") {
            path(stroke = SolidColor(Color.Black), strokeLineWidth = 2f, strokeLineCap = StrokeCap.Square, strokeLineJoin = StrokeJoin.Miter) {
                moveTo(12f, 4f); lineTo(21f, 19f); lineTo(3f, 19f); close()
                moveTo(12f, 10f); lineTo(12f, 14f)
                moveTo(12f, 16.5f); lineTo(12f, 16.6f)
            }
        }
    }

    val Undo: ImageVector by lazy {
        strokeIcon("RatchetUndo") {
            path(stroke = SolidColor(Color.Black), strokeLineWidth = 2f, strokeLineCap = StrokeCap.Square, strokeLineJoin = StrokeJoin.Miter) {
                moveTo(9f, 7f); lineTo(4f, 11f); lineTo(9f, 15f)
                moveTo(4f, 11f); lineTo(15f, 11f); lineTo(19f, 11f); lineTo(19f, 18f)
            }
        }
    }

    val Trash: ImageVector by lazy {
        strokeIcon("RatchetTrash") {
            path(stroke = SolidColor(Color.Black), strokeLineWidth = 2f, strokeLineCap = StrokeCap.Square, strokeLineJoin = StrokeJoin.Miter) {
                moveTo(4f, 7f); lineTo(20f, 7f)
                moveTo(9f, 4f); lineTo(15f, 4f)
                moveTo(6f, 7f); lineTo(7f, 20f); lineTo(17f, 20f); lineTo(18f, 7f)
                moveTo(10f, 11f); lineTo(10f, 16f)
                moveTo(14f, 11f); lineTo(14f, 16f)
            }
        }
    }

    val All: List<Pair<String, ImageVector>> by lazy {
        listOf(
            "Check" to Check,
            "Plus" to Plus,
            "Close" to Close,
            "Today" to Today,
            "Tasks" to Tasks,
            "Habits" to Habits,
            "Calendar" to Calendar,
            "Settings" to Settings,
            "Timer" to Timer,
            "Warning" to Warning,
            "Undo" to Undo,
            "Trash" to Trash
        )
    }
}
