package org.jellyfin.androidtv.fork

import androidx.compose.foundation.layout.padding
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val RaisedCardRadius = 12.dp
private const val SHADOW_STEPS = 8

/**
 * Fork: give a card a raised look with a soft shadow, like the JellySkin web theme does.
 *
 * The outer padding moves the cards a bit apart and leaves room for the shadow. The shadow is drawn by hand because an elevation shadow
 * gets cut off at the edge of the card view.
 */
fun forkRaisedCardModifier(): Modifier = Modifier
	.padding(horizontal = 4.dp, vertical = 3.dp)
	.drawBehind {
		val radius = RaisedCardRadius.toPx()
		val spread = 3.dp.toPx()

		// Stack a few translucent shapes that grow in size for a soft edge
		for (step in SHADOW_STEPS downTo 1) {
			val grow = spread * step / SHADOW_STEPS
			drawRoundRect(
				color = Color.Black.copy(alpha = 0.05f),
				topLeft = Offset(-grow, -grow),
				size = Size(size.width + grow * 2, size.height + grow * 2),
				cornerRadius = CornerRadius(radius + grow),
			)
		}
	}
