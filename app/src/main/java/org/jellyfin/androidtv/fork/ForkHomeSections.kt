package org.jellyfin.androidtv.fork

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import org.jellyfin.sdk.api.client.ApiClient
import org.jellyfin.sdk.api.client.HttpMethod
import org.jellyfin.sdk.model.api.BaseItemDto
import java.util.UUID

/**
 * Fork: client for the server plugin "Home Screen Sections", which decides the rows of the home screen in the web client.
 *
 * The plugin is not part of the Jellyfin API, so the requests are made by hand. Every function throws when the plugin is missing
 * or answers with something unexpected, callers fall back to the regular home screen in that case.
 */
@Serializable
data class ForkHomeSection(
	/** Kind of the section, like "Genre". Several sections can share a kind. */
	@SerialName("Section") val section: String = "",
	/** The title to show for the row. */
	@SerialName("DisplayText") val displayText: String? = null,
	/** Tells sections of the same kind apart, the name of the genre for example. */
	@SerialName("AdditionalData") val additionalData: String? = null,
	/** "Portrait", "Landscape" or "Square". */
	@SerialName("ViewMode") val viewMode: String? = null,
)

@Serializable
private data class ForkHomeMeta(
	@SerialName("Enabled") val enabled: Boolean = false,
)

@Serializable
private data class ForkHomeSectionList(
	@SerialName("Items") val items: List<ForkHomeSection> = emptyList(),
)

@Serializable
private data class ForkHomeItemList(
	@SerialName("Items") val items: List<BaseItemDto> = emptyList(),
)

private val forkHomeJson = Json { ignoreUnknownKeys = true }

private suspend inline fun <reified T> ApiClient.forkHomeGet(
	path: String,
	pathParameters: Map<String, Any?> = emptyMap(),
	queryParameters: Map<String, Any?> = emptyMap(),
): T {
	val response = request(HttpMethod.GET, path, pathParameters, queryParameters)
	return forkHomeJson.decodeFromString<T>(response.body.decodeToString())
}

/** Whether the plugin replaces the home screen on this server. */
suspend fun forkHomeEnabled(api: ApiClient): Boolean = api.forkHomeGet<ForkHomeMeta>("/HomeScreen/Meta").enabled

/** The sections the current user sees, in the order of the server. */
suspend fun forkHomeSections(api: ApiClient, userId: UUID): List<ForkHomeSection> = api.forkHomeGet<ForkHomeSectionList>(
	path = "/HomeScreen/Sections",
	queryParameters = mapOf("UserId" to userId.toString()),
).items

/** The items of one section. */
suspend fun forkHomeSectionItems(api: ApiClient, userId: UUID, section: ForkHomeSection): List<BaseItemDto> = api.forkHomeGet<ForkHomeItemList>(
	path = "/HomeScreen/Section/{section}",
	pathParameters = mapOf("section" to section.section),
	queryParameters = mapOf("UserId" to userId.toString(), "AdditionalData" to section.additionalData),
).items
