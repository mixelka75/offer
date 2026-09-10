package ru.offer.server

import io.ktor.http.*
import io.ktor.serialization.kotlinx.json.*
import io.ktor.server.application.*
import io.ktor.server.engine.*
import io.ktor.server.netty.*
import io.ktor.server.plugins.*
import io.ktor.server.plugins.contentnegotiation.*
import io.ktor.server.plugins.statuspages.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import ru.offer.core.*

@Serializable
data class ServiceStatus(val status: String = "ok", val mode: String = "local-rules", val version: String = "0.1.0", val payments: Boolean = false)

@Serializable
data class ErrorResponse(val error: String)

@Serializable
data class QuestionsResponse(val questions: List<String>, val mode: String = "local-rules")

@Serializable
data class FeedbackResponse(val feedback: String, val mode: String = "local-rules")

fun Application.offerModule() {
    install(ContentNegotiation) { json(Json { encodeDefaults = true }) }
    install(StatusPages) {
        exception<BadRequestException> { call, _ -> call.respond(HttpStatusCode.BadRequest, ErrorResponse("Неверный формат запроса")) }
        exception<IllegalArgumentException> { call, e -> call.respond(HttpStatusCode.BadRequest, ErrorResponse(e.message ?: "Неверные данные")) }
    }
    routing {
        get("/health") { call.respond(ServiceStatus()) }
        post("/v1/analyze") {
            val request = call.receive<AnalyzeRequest>()
            require(request.job.title.isNotBlank() && request.job.company.isNotBlank()) { "Нужны должность и компания" }
            require(request.job.description.length <= 50000 && request.profile.resumeText.length <= 262144 && request.facts.size <= 200 && request.job.requirements.size <= 100) { "Превышен размер входных данных" }
            call.respond(OfferEngine.analyze(request.profile, request.facts, request.job))
        }
        post("/v1/interview/questions") {
            val request = call.receive<InterviewRequest>()
            require(request.job.title.isNotBlank()) { "Укажите должность" }
            call.respond(QuestionsResponse(OfferEngine.questions(request.profile, request.job)))
        }
        post("/v1/interview/feedback") {
            val request = call.receive<FeedbackRequest>()
            require(request.answer.trim().length in 10..20000) { "Ответ должен содержать от 10 до 20000 символов" }
            call.respond(FeedbackResponse(OfferEngine.feedback(request.answer)))
        }
    }
}

fun main() {
    val port = System.getenv("OFFER_PORT")?.toIntOrNull() ?: 8080
    embeddedServer(Netty, host = "127.0.0.1", port = port, module = Application::offerModule).start(wait = true)
}
