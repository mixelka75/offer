package ru.offer.server

import io.ktor.client.request.*
import io.ktor.client.statement.*
import io.ktor.http.*
import io.ktor.server.testing.*
import kotlin.test.*

class ServerTest {
    @Test fun `health exposes demo mode and disabled payments`() = testApplication {
        application { offerModule() }
        val response = client.get("/health")
        assertEquals(HttpStatusCode.OK, response.status)
        assertTrue(response.bodyAsText().contains("local-rules"))
        assertTrue(response.bodyAsText().contains("\"payments\":false"))
    }

    @Test fun `analysis returns input grounded draft`() = testApplication {
        application { offerModule() }
        val response = client.post("/v1/analyze") {
            contentType(ContentType.Application.Json)
            setBody("""{"profile":{"name":"Анна","skills":["Kotlin"]},"facts":[],"job":{"id":"1","title":"Разработчик","company":"Пример","requirements":["Kotlin","Room"]}}""")
        }
        assertEquals(HttpStatusCode.OK, response.status)
        assertTrue(response.bodyAsText().contains("DECLARED"))
        assertTrue(response.bodyAsText().contains("MISSING"))
        assertTrue(response.bodyAsText().contains("Анна"))
    }

    @Test fun `malformed requests and blank answers fail cleanly`() = testApplication {
        application { offerModule() }
        val badJson = client.post("/v1/analyze") { contentType(ContentType.Application.Json); setBody("{") }
        assertEquals(HttpStatusCode.BadRequest, badJson.status)
        val shortAnswer = client.post("/v1/interview/feedback") { contentType(ContentType.Application.Json); setBody("""{"question":"Пример?","answer":" "}""") }
        assertEquals(HttpStatusCode.BadRequest, shortAnswer.status)
    }
}
