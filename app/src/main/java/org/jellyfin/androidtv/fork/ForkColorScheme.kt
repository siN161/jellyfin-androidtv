package org.jellyfin.androidtv.fork

import androidx.compose.ui.graphics.Color
import org.jellyfin.androidtv.ui.base.ColorScheme
import org.jellyfin.androidtv.ui.base.colorScheme

// Keep in sync with res/values/fork_theme_mauve.xml
private val MauveBackground = Color(0xFF0D0812)
private val MauveSurface = Color(0xFF31202F)
private val MauveAccent = Color(0xFFBB81B2)
private val MauveFocus = Color(0xFFD19FC9)
private val MauveOnFocus = Color(0xFF2A1830)

/**
 * Fork: the upstream color scheme with the "Mauve" colors of the JellySkin web theme.
 */
fun forkColorScheme(): ColorScheme = colorScheme().copy(
	background = MauveBackground,
	surface = MauveSurface,
	buttonFocused = MauveFocus,
	onButtonFocused = MauveOnFocus,
	inputFocused = MauveFocus,
	listButtonFocused = Color(0xFF412659),
	rangeControlFill = MauveAccent,
	badge = Color(0xFF724B6C),
)
