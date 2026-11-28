package com.anangkur.mediku.data.remote.mapper

import com.anangkur.mediku.data.model.news.Article
import com.anangkur.mediku.data.remote.model.news.ArticleRemoteModel
import com.anangkur.mediku.data.remote.model.news.Source
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ArticleMapperTest {

    private val mapper = ArticleMapper()

    private fun remoteArticle() = ArticleRemoteModel(
        author = "Jane Doe",
        title = "Cycle tracking basics",
        description = "What to log",
        url = "https://example.com/article",
        urlToImage = "https://example.com/article.png",
        publishedAt = "2026-11-23T05:00:00Z",
        content = "Body text",
        source = Source(id = "health-daily", name = "Health Daily")
    )

    @Test
    fun `maps every remote field into the data model`() {
        val article = mapper.mapFromRemote(remoteArticle())

        assertEquals("Jane Doe", article.author)
        assertEquals("Cycle tracking basics", article.title)
        assertEquals("What to log", article.description)
        assertEquals("https://example.com/article", article.url)
        assertEquals("https://example.com/article.png", article.urlToImage)
        assertEquals("2026-11-23T05:00:00Z", article.publishedAt)
        assertEquals("Body text", article.content)
        assertEquals("health-daily", article.sourceId)
        assertEquals("Health Daily", article.sourceName)
    }

    @Test
    fun `missing source maps to null source fields`() {
        val article = mapper.mapFromRemote(remoteArticle().copy(source = null))

        assertNull(article.sourceId)
        assertNull(article.sourceName)
    }

    @Test
    fun `maps back to a remote model`() {
        val article = Article(
            title = "Cycle tracking basics",
            author = "Jane Doe",
            url = "https://example.com/article",
            sourceId = "health-daily",
            sourceName = "Health Daily"
        )

        val remote = mapper.mapToRemote(article)

        assertEquals("Cycle tracking basics", remote.title)
        assertEquals("Jane Doe", remote.author)
        assertEquals("https://example.com/article", remote.url)
        assertEquals("health-daily", remote.source?.id)
        assertEquals("Health Daily", remote.source?.name)
    }

    @Test
    fun `null source fields map back to empty strings`() {
        val remote = mapper.mapToRemote(Article(title = "No source", sourceId = null, sourceName = null))

        assertEquals("", remote.source?.id)
        assertEquals("", remote.source?.name)
    }

    @Test
    fun `remote round trip preserves the fields the app reads`() {
        val original = remoteArticle()

        val roundTripped = mapper.mapToRemote(mapper.mapFromRemote(original))

        assertEquals(original.title, roundTripped.title)
        assertEquals(original.author, roundTripped.author)
        assertEquals(original.description, roundTripped.description)
        assertEquals(original.url, roundTripped.url)
        assertEquals(original.urlToImage, roundTripped.urlToImage)
        assertEquals(original.publishedAt, roundTripped.publishedAt)
        assertEquals(original.content, roundTripped.content)
        assertEquals(original.source, roundTripped.source)
    }
}
