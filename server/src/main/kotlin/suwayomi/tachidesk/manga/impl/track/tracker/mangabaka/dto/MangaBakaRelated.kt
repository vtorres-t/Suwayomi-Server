package suwayomi.tachidesk.manga.impl.track.tracker.mangabaka.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import suwayomi.tachidesk.manga.impl.track.tracker.model.TrackRelated

private val RELATED_TITLE_PRIORITIES = listOf("en", "ja-Latn", "ja", "ko-Latn", "ko", "zh-Latn", "zh")

@Serializable
data class MangaBakaRelationshipsResult(
    val data: List<MangaBakaRelationshipItem>? = null,
)

@Serializable
data class MangaBakaRelationshipItem(
    @SerialName("relation_type")
    val relationType: String? = null,
    val series: MangaBakaRelatedSeries,
)

@Serializable
data class MangaBakaSimilarResult(
    val data: List<MangaBakaSimilarItem>? = null,
)

@Serializable
data class MangaBakaSimilarItem(
    val series: MangaBakaRelatedSeries,
)

@Serializable
data class MangaBakaRelatedSeries(
    val id: Long,
    val title: String? = null,
    val cover: JsonObject? = null,
    val titles: List<MangaBakaItemTitle>? = null,
) {
    fun chooseBestTitle(): String {
        val bestTitlePerLanguage =
            RELATED_TITLE_PRIORITIES.associateWith { lang ->
                titles
                    ?.filter { it.language == lang }
                    ?.minByOrNull {
                        when {
                            it.isPrimary -> 0
                            "official" in it.traits -> 1
                            "native" in it.traits -> 2
                            else -> 3
                        }
                    }
            }

        return RELATED_TITLE_PRIORITIES
            .firstNotNullOfOrNull { bestTitlePerLanguage[it]?.title }
            ?: titles?.firstOrNull()?.title
            ?: title
            ?: "ID: $id - Could not find name! (report on the MangaBaka Discord)"
    }

    fun getCoverUrl(): String {
        val x250 = cover?.get("x250") ?: return ""
        return when (x250) {
            is JsonPrimitive -> x250.content
            is JsonObject -> x250.jsonObject["x1"]?.jsonPrimitive?.content ?: ""
            else -> ""
        }
    }

    fun toTrackRelated(relationType: String?) =
        TrackRelated(
            remoteId = id,
            title = chooseBestTitle(),
            coverUrl = getCoverUrl(),
            trackingUrl = "https://mangabaka.org",
            relationType = relationType,
        )
}
