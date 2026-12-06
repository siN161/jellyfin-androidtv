package org.jellyfin.androidtv.fork

import android.graphics.Bitmap
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.asImageBitmap

/**
 * Fork: blur an image by scaling it down and applying a box blur a few times.
 *
 * Unlike Modifier.blur this also works on Android 11 and older. The result is a small bitmap that is supposed to be scaled up when drawn.
 *
 * @param width Width of the returned bitmap, a lower value gives a stronger blur.
 * @param radius Radius of the box blur in pixels of the returned bitmap.
 */
fun forkBlur(source: ImageBitmap, width: Int = 384, radius: Int = 3, passes: Int = 3): ImageBitmap {
	val original = source.asAndroidBitmap()
	// Pixels of hardware bitmaps can't be read
	val readable = when (original.config) {
		Bitmap.Config.HARDWARE -> original.copy(Bitmap.Config.ARGB_8888, false)
		else -> original
	}

	val w = width.coerceAtMost(readable.width)
	val h = (readable.height * w / readable.width).coerceAtLeast(1)
	val scaled = Bitmap.createScaledBitmap(readable, w, h, true)

	val pixels = IntArray(w * h)
	val buffer = IntArray(w * h)
	scaled.getPixels(pixels, 0, w, 0, 0, w, h)

	repeat(passes) {
		// Horizontal, then vertical
		boxBlur(pixels, buffer, lineCount = h, lineLength = w, lineStride = w, pixelStride = 1, radius = radius)
		boxBlur(buffer, pixels, lineCount = w, lineLength = h, lineStride = 1, pixelStride = w, radius = radius)
	}

	return Bitmap.createBitmap(pixels, w, h, Bitmap.Config.ARGB_8888).asImageBitmap()
}

@Suppress("LongParameterList")
private fun boxBlur(
	source: IntArray,
	target: IntArray,
	lineCount: Int,
	lineLength: Int,
	lineStride: Int,
	pixelStride: Int,
	radius: Int,
) {
	val window = radius * 2 + 1
	val last = lineLength - 1

	for (line in 0 until lineCount) {
		val start = line * lineStride
		var r = 0
		var g = 0
		var b = 0

		// Fill the window for the first pixel, pixels outside of the image repeat the edge
		for (i in -radius..radius) {
			val color = source[start + i.coerceIn(0, last) * pixelStride]
			r += color shr 16 and 0xFF
			g += color shr 8 and 0xFF
			b += color and 0xFF
		}

		for (i in 0 until lineLength) {
			target[start + i * pixelStride] = (0xFF shl 24) or (r / window shl 16) or (g / window shl 8) or (b / window)

			// Slide the window
			val removed = source[start + (i - radius).coerceIn(0, last) * pixelStride]
			val added = source[start + (i + radius + 1).coerceIn(0, last) * pixelStride]
			r += (added shr 16 and 0xFF) - (removed shr 16 and 0xFF)
			g += (added shr 8 and 0xFF) - (removed shr 8 and 0xFF)
			b += (added and 0xFF) - (removed and 0xFF)
		}
	}
}
