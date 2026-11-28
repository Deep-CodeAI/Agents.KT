package agents_engine.model

import agents_engine.generation.LenientJsonParser
import agents_engine.mcp.McpJson
import java.awt.image.BufferedImage
import java.net.URI
import java.net.http.HttpClient
import java.net.http.HttpRequest
import java.net.http.HttpResponse
import java.time.Duration
import java.util.Base64
import javax.imageio.ImageIO
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue
import kotlin.test.fail
import org.junit.jupiter.api.Tag

/** Live REST checks for the Grok Imagine image generation and JSON editing endpoints. */
@Tag("live-cloud-api")
class XaiImagineIntegrationTest {
    @Test
    fun `Imagine generates a landscape image from text`() {
        val image = requestImage(
            endpoint = "generations",
            fields = mapOf("prompt" to "A simple illustration of a red kite on a blue sky.", "aspect_ratio" to "3:2"),
        )

        assertTrue(image.width > image.height, "Expected a landscape image, got ${image.width}x${image.height}")
    }

    @Test
    fun `Imagine edits a PNG supplied as an inline image`() {
        val source = VisionFixtures.toBase64(VisionFixtures.housePng())
        val image = requestImage(
            endpoint = "edits",
            fields = mapOf(
                "prompt" to "Recolor the red roof of this house blue. Keep the layout and the rest of the drawing.",
                "image" to mapOf("type" to "image_url", "url" to "data:image/png;base64,$source"),
                "aspect_ratio" to "1:1",
            ),
        )

        assertEquals(image.width, image.height, "Expected a square image")
    }

    private fun requestImage(endpoint: String, fields: Map<String, Any>): BufferedImage {
        val apiKey = xaiTestApiKey()
        val model = System.getenv("XAI_TEST_IMAGE_MODEL") ?: "grok-imagine-image-2.0"
        val body = mapOf(
            "model" to model,
            "response_format" to "b64_json",
            "n" to 1,
            "quality" to "low",
            "resolution" to "1k",
        ) + fields
        val request = HttpRequest.newBuilder(URI.create("https://api.x.ai/v1/images/$endpoint"))
            .version(HttpClient.Version.HTTP_1_1)
            .timeout(Duration.ofSeconds(120))
            .header("Authorization", "Bearer $apiKey")
            .header("Content-Type", "application/json")
            .POST(HttpRequest.BodyPublishers.ofString(McpJson.encode(body)))
            .build()
        val response = HttpClient.newHttpClient().send(request, HttpResponse.BodyHandlers.ofString())
        if (response.statusCode() !in 200..299) {
            val detail = response.body().replace(apiKey, "[redacted]").take(400)
            fail("xAI /images/$endpoint returned HTTP ${response.statusCode()}: $detail")
        }

        val payload = LenientJsonParser.parse(response.body()) as? Map<*, *>
        val results = assertNotNull(payload?.get("data") as? List<*>, "Expected an image result array")
        assertEquals(1, results.size)
        val result = results.single() as? Map<*, *>
        val base64 = assertNotNull(result?.get("b64_json") as? String, "Expected an inline image in b64_json")
        val bytes = Base64.getDecoder().decode(base64)
        return assertNotNull(ImageIO.read(bytes.inputStream()), "Expected decodable image bytes")
    }
}
