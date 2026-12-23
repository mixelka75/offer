package ru.offer.app.data

import java.io.InputStream
import java.net.HttpURLConnection
import java.net.URL
import java.util.UUID
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put

/** Error returned by the server. [message] is in Russian and can be shown to the user. */
class ApiException(val code: Int, message: String) : Exception(message)

/**
 * Offer Go API (contract: `openapi.json` in the offer-backend repository).
 *
 * All calls block, so call them off the main thread.
 */
interface OfferApi {
    fun catalog(): Catalog

    fun vacancies(query: VacancyQuery, page: Int): VacancyPage

    fun signIn(login: String, password: String, register: Boolean): Auth

    fun signOut(token: String)

    fun deleteAccount(token: String)

    fun state(token: String): CareerState

    fun usage(token: String): UsageInfo

    /**
     * Changes the user's state (`profile`, `resume`, `job`, `application`, `step`, `legacy`).
     * [body] carries the `revision` the change is based on; a stale one fails with 409.
     */
    fun command(token: String, kind: String, body: JsonObject): CareerState

    /**
     * Runs an AI scenario. Repeating a request with the same [idempotencyKey] and body returns the
     * stored result instead of calling the model again.
     */
    fun ai(token: String, kind: String, idempotencyKey: String, body: JsonObject): AiResult

    /** Extracts text from a PDF, DOCX or TXT file into an unconfirmed resume draft. */
    fun importResume(token: String, fileName: String, content: InputStream): ImportResult
}

/** [OfferApi] over plain [HttpURLConnection]. [baseUrl] is read on every call. */
class HttpOfferApi(private val baseUrl: () -> String) : OfferApi {

    override fun catalog(): Catalog = get("/v1/catalog")

    override fun vacancies(query: VacancyQuery, page: Int): VacancyPage = get(query.path(page))

    override fun signIn(login: String, password: String, register: Boolean): Auth =
        post(
            if (register) "/v1/auth/register" else "/v1/auth/login",
            body =
                buildJsonObject {
                    put("login", login)
                    put("password", password)
                },
        )

    override fun signOut(token: String) {
        send("DELETE", "/v1/session", token)
    }

    override fun deleteAccount(token: String) {
        send("DELETE", "/v1/account", token)
    }

    override fun state(token: String): CareerState = get("/v1/state", token)

    override fun usage(token: String): UsageInfo = get("/v1/usage", token)

    override fun command(token: String, kind: String, body: JsonObject): CareerState =
        post("/v1/commands/$kind", token, body)

    override fun ai(
        token: String,
        kind: String,
        idempotencyKey: String,
        body: JsonObject,
    ): AiResult = post("/v1/ai/$kind", token, body, idempotencyKey)

    override fun importResume(token: String, fileName: String, content: InputStream): ImportResult {
        val boundary = "offer-${UUID.randomUUID()}"
        val safeName = fileName.replace(Regex("[\r\n\"\\\\]"), "_")
        val connection = open("/v1/resumes/import", token)
        try {
            connection.requestMethod = "POST"
            connection.readTimeout = UPLOAD_TIMEOUT_MS
            connection.doOutput = true
            connection.setRequestProperty("Content-Type", "multipart/form-data; boundary=$boundary")
            connection.setChunkedStreamingMode(8192)
            connection.outputStream.use { out ->
                out.write(
                    ("--$boundary\r\n" +
                            "Content-Disposition: form-data; name=\"file\"; filename=\"$safeName\"\r\n" +
                            "Content-Type: application/octet-stream\r\n\r\n")
                        .toByteArray()
                )
                copyWithLimit(content, out)
                out.write("\r\n--$boundary--\r\n".toByteArray())
            }
            return WireJson.decodeFromString(readResponse(connection))
        } finally {
            connection.disconnect()
        }
    }

    private inline fun <reified T> get(path: String, token: String = ""): T =
        WireJson.decodeFromString(send("GET", path, token))

    private inline fun <reified T> post(
        path: String,
        token: String = "",
        body: JsonObject,
        idempotencyKey: String? = null,
    ): T = WireJson.decodeFromString(send("POST", path, token, body, idempotencyKey))

    private fun send(
        method: String,
        path: String,
        token: String = "",
        body: JsonElement? = null,
        idempotencyKey: String? = null,
    ): String {
        val connection = open(path, token)
        try {
            connection.requestMethod = method
            connection.readTimeout = READ_TIMEOUT_MS
            idempotencyKey?.let { connection.setRequestProperty("Idempotency-Key", it) }
            if (body != null) {
                connection.doOutput = true
                connection.setRequestProperty("Content-Type", "application/json")
                connection.outputStream.use { it.write(body.toString().toByteArray()) }
            }
            return readResponse(connection)
        } finally {
            connection.disconnect()
        }
    }

    private fun open(path: String, token: String): HttpURLConnection =
        (URL(baseUrl() + path).openConnection() as HttpURLConnection).apply {
            connectTimeout = CONNECT_TIMEOUT_MS
            setRequestProperty("Accept", "application/json")
            if (token.isNotEmpty()) setRequestProperty("Authorization", "Bearer $token")
        }

    /** Returns the body of a 2xx response or throws [ApiException] with the server's message. */
    private fun readResponse(connection: HttpURLConnection): String {
        val status = connection.responseCode
        val stream = if (status in 200..299) connection.inputStream else connection.errorStream
        val text = stream?.bufferedReader()?.use { it.readText() }.orEmpty()
        if (status !in 200..299) {
            val message =
                runCatching {
                        WireJson.parseToJsonElement(text)
                            .jsonObject["error"]!!
                            .jsonPrimitive
                            .content
                    }
                    .getOrDefault("Сервер недоступен ($status)")
            throw ApiException(status, message)
        }
        return text
    }

    private fun copyWithLimit(input: InputStream, output: java.io.OutputStream) {
        val buffer = ByteArray(8192)
        var total = 0
        while (true) {
            val read = input.read(buffer)
            if (read < 0) break
            total += read
            require(total <= MAX_UPLOAD_BYTES) { "Файл больше 5 МБ" }
            output.write(buffer, 0, read)
        }
    }

    private companion object {
        const val CONNECT_TIMEOUT_MS = 10_000
        /** Longer than the server's own AI timeout, so a slow model answer is not cut off. */
        const val READ_TIMEOUT_MS = 100_000
        const val UPLOAD_TIMEOUT_MS = 30_000
        const val MAX_UPLOAD_BYTES = 5 * 1024 * 1024
    }
}
