package suwayomi.tachidesk.manga.impl.track.tracker.mangabaka.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

private val RELATED_TITLE_PRIORITIES = listOf("en", "ja-Latn", "ja", "ko-Latn", "ko", "zh-Latn", "zh")

@Serializable
data class MangaBakaRelatedResult(
    val data: List<MangaBakaRelatedItem>?,
)

@Serializable
data class MangaBakaRelatedItem(
    val id: Long,
    @SerialName("relation_type")
    val relationType: String?,
    val cover: MangaBakaCover?,
    val titles: List<MangaBakaItemTitle>?,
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
            ?: "ID: $id - Could not find name! (report on the MangaBaka Discord)"
    }
}
