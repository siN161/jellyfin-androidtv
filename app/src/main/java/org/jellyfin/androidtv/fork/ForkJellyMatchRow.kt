package org.jellyfin.androidtv.fork

import org.jellyfin.androidtv.constant.ChangeTriggerType
import org.jellyfin.androidtv.data.repository.ItemRepository
import org.jellyfin.androidtv.ui.browsing.BrowseRowDef
import org.jellyfin.androidtv.ui.home.HomeFragmentBrowseRowDefRow
import org.jellyfin.androidtv.ui.home.HomeFragmentRow
import org.jellyfin.sdk.api.client.ApiClient
import org.jellyfin.sdk.api.client.extensions.itemsApi
import org.jellyfin.sdk.model.api.BaseItemKind
import org.jellyfin.sdk.model.api.request.GetItemsRequest
import timber.log.Timber

/** Fork: name of the playlist that the JellyMatch web app keeps on the server. */
const val FORK_JELLYMATCH_PLAYLIST_NAME = "JellyMatch"
private const val JELLYMATCH_CHUNK_SIZE = 50

/**
 * Fork: a home row with the movies of the "JellyMatch" playlist, newest pick first.
 *
 * JellyMatch writes the movie a round decided on into that playlist, so this row only reads. The items are requested through the
 * regular items query with the playlist as parent, which keeps the order of the playlist. Returns null when the current user has no
 * such playlist, the row is left out in that case.
 *
 * The row is not a home section setting on purpose: those settings are stored on the server and shared with clients that do not know
 * a fork value and overwrite it with their default.
 */
suspend fun forkJellyMatchRow(api: ApiClient): HomeFragmentRow? {
	val playlist = runCatching {
		api.itemsApi.getItems(
			includeItemTypes = setOf(BaseItemKind.PLAYLIST),
			recursive = true,
		).content.items.firstOrNull { it.name == FORK_JELLYMATCH_PLAYLIST_NAME }
	}.onFailure { error ->
		Timber.w(error, "Fork: unable to look up the JellyMatch playlist")
	}.getOrNull() ?: return null

	val query = GetItemsRequest(
		parentId = playlist.id,
		fields = ItemRepository.browseFields,
		imageTypeLimit = 1,
	)

	return HomeFragmentBrowseRowDefRow(
		BrowseRowDef(
			FORK_JELLYMATCH_PLAYLIST_NAME,
			query,
			JELLYMATCH_CHUNK_SIZE,
			false,
			true,
			arrayOf(ChangeTriggerType.LibraryUpdated, ChangeTriggerType.MoviePlayback),
		)
	)
}
