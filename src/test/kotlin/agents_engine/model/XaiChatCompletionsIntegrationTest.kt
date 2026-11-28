package agents_engine.model

import java.nio.file.Files
import java.nio.file.Path
import kotlin.test.Test
import kotlin.test.assertIs
import kotlin.test.assertTrue
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.runBlocking
import org.junit.jupiter.api.Assumptions.assumeTrue
import org.junit.jupiter.api.Tag

/** Live compatibility checks for xAI's Chat Completions API through [OpenAiClient]. */
@Tag("live-cloud-api")
class XaiChatCompletionsIntegrationTest {
    @Test
    fun `chat returns text and token usage`() {
        val response = assertIs<LlmResponse.Text>(client().chat(messages))

        assertTrue(response.content.isNotBlank(), "Expected a non-blank chat response")
        assertTrue((response.tokenUsage?.total ?: 0) > 0, "Expected positive token usage")
    }

    @Test
    fun `stream emits text and terminates`() {
        val client = client()
        val chunks = runBlocking { client.chatStream(messages).toList() }

        assertTrue(chunks.filterIsInstance<LlmChunk.TextDelta>().any { it.text.isNotBlank() })
        assertIs<LlmChunk.End>(chunks.lastOrNull())
    }

    @Test
    fun `Grok identifies a house from an inline image`() {
        val image = ImagePart(VisionFixtures.toBase64(VisionFixtures.housePng()), ImagePart.WireMime.Png)
        val message = LlmMessage("user", "Name the object depicted in this image.", images = listOf(image))
        val response = assertIs<LlmResponse.Text>(client().chat(listOf(message)))

        assertTrue(response.content.contains("house", ignoreCase = true), "Grok answered: ${response.content}")
    }

    private fun client(): OpenAiClient =
        OpenAiClient(
            apiKey = xaiTestApiKey(),
            model = System.getenv("XAI_TEST_MODEL") ?: "grok-4.7",
            baseUrl = "https://api.x.ai",
            providerName = "xai",
            providerLabel = "xAI",
            maxTokens = 512,
        )

    private val messages = listOf(LlmMessage("user", "Reply with exactly the word pong."))
}

internal fun xaiTestApiKey(): String {
    val keyPath = Path.of(".secrets", "xai-key")
    val key = if (Files.isReadable(keyPath)) Files.readString(keyPath).trim() else ""
    val apiKey = key.ifBlank { System.getenv("XAI_API_KEY").orEmpty().trim() }
    assumeTrue(apiKey.isNotEmpty(), "Set XAI_API_KEY or place a key in .secrets/xai-key")
    return apiKey
}
