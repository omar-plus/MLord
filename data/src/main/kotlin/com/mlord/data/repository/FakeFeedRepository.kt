package com.mlord.data.repository

import com.mlord.data.fake.FakeDataSource
import com.mlord.domain.model.FeedItem
import com.mlord.domain.repository.FeedRepository
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map

@Singleton
class FakeFeedRepository @Inject constructor(
    private val source: FakeDataSource,
) : FeedRepository {

    override fun observeFeed(): Flow<List<FeedItem>> =
        combine(source.libraryIds, source.readChapterIds, source.refreshTick) { library, read, _ ->
            library.mapNotNull { id ->
                val manga = source.mangaSnapshot(id) ?: return@mapNotNull null
                val chapters = source.chaptersByManga[id].orEmpty()
                    .sortedByDescending { it.number.order }
                    .take(2)
                chapters.map { chapter ->
                    FeedItem(
                        manga = manga,
                        chapterNumber = chapter.number,
                        publishedAt = chapter.releasedAt,
                        isRead = chapter.id in read,
                    )
                }
            }.flatten().sortedByDescending { it.publishedAt }
        }

    override suspend fun refresh() {
        delay(700)
        source.refreshTick.value = source.refreshTick.value + 1
    }
}
