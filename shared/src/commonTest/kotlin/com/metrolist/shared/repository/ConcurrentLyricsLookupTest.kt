package com.metrolist.shared.repository

import com.metrolist.shared.api.lyrics.LyricsFetcher
import com.metrolist.shared.api.lyrics.LyricsTranslationClient
import com.metrolist.shared.model.LyricsProvider
import com.metrolist.shared.model.LyricsWithProvider
import com.metrolist.shared.settings.Settings
import com.russhwolf.settings.MapSettings
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.async
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import kotlin.test.Test
import kotlin.test.assertEquals

class ConcurrentLyricsLookupTest {
    @Test
    fun aFastLineResultCanAppearWhileWaitingForWordTiming() =
        runBlocking {
            val oldSettings = Settings.sharedOverrideForTest()
            Settings.replaceSharedForTest(Settings(MapSettings()).apply { preferWordSyncedLyrics = true })
            val client = HttpClient(MockEngine { error("Unexpected HTTP request") })
            try {
                val wordResultReady = CompletableDeferred<Unit>()
                val available = CompletableDeferred<LyricsWithProvider>()
                val lineLyrics = LyricsWithProvider("[00:01.00]A genuine test phrase", "Unison")
                val wordLyrics = LyricsWithProvider("[00:01.00]A <00:01.50>genuine phrase<00:02.00>", "BetterLyrics")
                val fetcher =
                    object : LyricsFetcher {
                        override suspend fun getLyrics(
                            title: String,
                            artist: String,
                            duration: Long?,
                            album: String?,
                            videoId: String?,
                            provider: LyricsProvider,
                            isVideoContext: Boolean,
                            singleAttempt: Boolean,
                        ): LyricsWithProvider? =
                            when (provider) {
                                LyricsProvider.BETTERLYRICS -> {
                                    wordResultReady.await()
                                    wordLyrics
                                }

                                LyricsProvider.UNISON -> {
                                    lineLyrics
                                }

                                else -> {
                                    null
                                }
                            }
                    }
                val repository = LyricsRepository(fetcher, LyricsTranslationClient(client), isOnline = { true })
                withTimeout(5_000) {
                    val lookup =
                        async {
                            repository.getLyrics(
                                "song",
                                "Title",
                                "Artist",
                                null,
                                preferredProviders = listOf(LyricsProvider.BETTERLYRICS, LyricsProvider.UNISON),
                                onLyricsAvailable = { available.complete(it) },
                            )
                        }
                    assertEquals(lineLyrics, available.await())
                    wordResultReady.complete(Unit)
                    assertEquals(wordLyrics, lookup.await())
                }
            } finally {
                Settings.replaceSharedForTest(oldSettings)
                client.close()
            }
        }
}
