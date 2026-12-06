package org.jellyfin.androidtv.fork

import android.content.Context
import androidx.leanback.widget.HeaderItem
import androidx.leanback.widget.ListRow
import androidx.leanback.widget.Row
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withTimeout
import org.jellyfin.androidtv.constant.ImageType
import org.jellyfin.androidtv.ui.home.HomeFragmentHelper
import org.jellyfin.androidtv.ui.home.HomeFragmentRow
import org.jellyfin.androidtv.ui.home.HomeFragmentViewsRow
import org.jellyfin.androidtv.ui.itemhandling.ItemRowAdapter
import org.jellyfin.androidtv.ui.presentation.CardPresenter
import org.jellyfin.androidtv.ui.presentation.MutableObjectAdapter
import org.jellyfin.sdk.api.client.ApiClient
import org.jellyfin.sdk.model.api.BaseItemDto
import timber.log.Timber
import java.util.UUID
import kotlin.time.Duration.Companion.seconds

private val FORK_HOME_TIMEOUT = 15.seconds

/**
 * Fork: the rows of the home screen as the server plugin "Home Screen Sections" arranges them for the current user, so the
 * television shows the same home screen as the web client.
 *
 * Returns null when the plugin is missing, turned off or does not answer in time. The caller shows the regular home screen then.
 *
 * Four kinds of sections keep the rows of the app, only their position comes from the server: the libraries, "continue watching"
 * and "next up" because those rows update themselves after playback, and JellyMatch because the plugin serves an outdated copy of
 * that playlist. Everything else is loaded once from the plugin, a section without items is left out.
 * The JellyMatch row is shown even when the server leaves its section out.
 */
suspend fun forkHomeRows(api: ApiClient, userId: UUID, helper: HomeFragmentHelper): List<HomeFragmentRow>? = runCatching {
	withTimeout(FORK_HOME_TIMEOUT) {
		if (!forkHomeEnabled(api)) return@withTimeout null

		val sections = forkHomeSections(api, userId)
		if (sections.isEmpty()) return@withTimeout null

		val rows = coroutineScope {
			sections.map { section -> async { forkHomeRowsOf(api, userId, helper, section) } }.awaitAll()
		}.toMutableList()

		// The server does not list the JellyMatch section reliably, the row goes below "continue watching" then
		if (sections.none { it.section == FORK_JELLYMATCH_PLAYLIST_NAME }) {
			val below = sections.indexOfFirst { it.section == "ContinueWatching" || it.section == "ContinueWatchingNextUp" }
			rows.add(if (below >= 0) below + 1 else rows.size, listOfNotNull(forkJellyMatchRow(api)))
		}

		rows.flatten()
	}
}.onFailure { error ->
	Timber.w(error, "Fork: unable to load the home screen sections of the server")
}.getOrNull()

private suspend fun forkHomeRowsOf(
	api: ApiClient,
	userId: UUID,
	helper: HomeFragmentHelper,
	section: ForkHomeSection,
): List<HomeFragmentRow> = when (section.section) {
	"MyMedia" -> listOf(HomeFragmentViewsRow(small = false))
	"ContinueWatching" -> listOf(helper.loadResumeVideo())
	"NextUp" -> listOf(helper.loadNextUp())
	"ContinueWatchingNextUp" -> listOf(helper.loadResumeVideo(), helper.loadNextUp())
	FORK_JELLYMATCH_PLAYLIST_NAME -> listOfNotNull(forkJellyMatchRow(api))
	else -> {
		// One failing section must not take the whole home screen with it
		val items = runCatching { forkHomeSectionItems(api, userId, section) }.onFailure { error ->
			Timber.w(error, "Fork: unable to load the home screen section %s", section.section)
		}.getOrDefault(emptyList())

		if (items.isEmpty()) emptyList()
		else listOf(ForkHomeItemsRow(section.displayText ?: section.section, items, landscape = section.viewMode == "Landscape"))
	}
}

/** Fork: a home row with a fixed list of items. */
private class ForkHomeItemsRow(
	private val title: String,
	private val items: List<BaseItemDto>,
	private val landscape: Boolean,
) : HomeFragmentRow {
	private companion object {
		val landscapeCardPresenter = CardPresenter(true, ImageType.THUMB, 126)
	}

	override fun addToRowsAdapter(context: Context, cardPresenter: CardPresenter, rowsAdapter: MutableObjectAdapter<Row>) {
		val presenter = if (landscape) landscapeCardPresenter else cardPresenter
		val rowAdapter = ItemRowAdapter(context, items, presenter, rowsAdapter, true)

		val row = ListRow(HeaderItem(title), rowAdapter)
		rowAdapter.setRow(row)
		rowAdapter.Retrieve()
		rowsAdapter.add(row)
	}
}
