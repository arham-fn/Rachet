package com.ratchet.app.ui.theme

import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp

enum class CornerStyle {
    CLIPPED,
    SHARP,
    CHAMFERED
}

@Immutable
data class RatchetShapes(
    val card: Shape,
    val button: Shape,
    val chip: Shape,
    val cell: Shape
)

object RatchetShapeTokens {
    fun forStyle(style: CornerStyle): RatchetShapes = when (style) {
        CornerStyle.CLIPPED -> RatchetShapes(
            card = CutCornerShape(topEnd = 10.dp, bottomStart = 10.dp),
            button = CutCornerShape(topEnd = 8.dp, bottomStart = 8.dp),
            chip = CutCornerShape(topEnd = 6.dp, bottomStart = 6.dp),
            cell = RectangleShape
        )

        CornerStyle.SHARP -> RatchetShapes(
            card = RectangleShape,
            button = RectangleShape,
            chip = RectangleShape,
            cell = RectangleShape
        )

        CornerStyle.CHAMFERED -> RatchetShapes(
            card = CutCornerShape(8.dp),
            button = CutCornerShape(6.dp),
            chip = CutCornerShape(4.dp),
            cell = RoundedCornerShape(0.dp)
        )
    }
}
