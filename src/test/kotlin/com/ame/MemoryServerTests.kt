package com.ame

import com.ame.client.MemoryApiClient
import com.ame.server.createServer
import io.ktor.client.engine.mock.*
import io.ktor.client.request.*
import io.ktor.http.*
import io.ktor.utils.io.*
import io.ktor.client.statement.*
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.*
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

class MemoryServerTests {
    private lateinit var serverWrapper: MCPServerTestWrapper
    private lateinit var apiClient: MemoryApiClient

    @BeforeEach
    fun setUp() {
        val mockEngine = MockEngine { request ->
            val bodyString = request.body.toByteArray().decodeToString()
            println("[DEBUG_LOG] Request body: $bodyString")
            val json = Json.decodeFromString<JsonObject>(bodyString)
            
            when (request.url.encodedPath) {
                "/mind-cache-primary" -> {
                    val command = json["command"]?.jsonPrimitive?.content
                    val input = json["input"]?.jsonPrimitive?.content

                    if (command == "question" || (command == null && input != "last" && input != "undo")) {
                        respond(
                            content = """{"answer": "The capital of France is Paris."}""",
                            status = HttpStatusCode.OK,
                            headers = headersOf(HttpHeaders.ContentType, "application/json")
                        )
                    } else if (command == "input") {
                        respond(
                            content = """{"answer": "$input"}""",
                            status = HttpStatusCode.OK,
                            headers = headersOf(HttpHeaders.ContentType, "application/json")
                        )
                    } else if (command == "testmodify") {
                        respond(
                            content = """{"answer": "Would update record 123 to: $input"}""",
                            status = HttpStatusCode.OK,
                            headers = headersOf(HttpHeaders.ContentType, "application/json")
                        )
                    } else if (command == "modify") {
                        respond(
                            content = """{"answer": "Successfully updated record 123."}""",
                            status = HttpStatusCode.OK,
                            headers = headersOf(HttpHeaders.ContentType, "application/json")
                        )
                    } else if (command == "reltest") {
                        respond(
                            content = """{"records": [{"text": "Record 1"}], "metrics": {"count": 1}}""",
                            status = HttpStatusCode.OK,
                            headers = headersOf(HttpHeaders.ContentType, "application/json")
                        )
                    } else if (command == "testanswer") {
                        respond(
                            content = """{"question": "$input", "answer": "Paris", "rating": 5.0}""",
                            status = HttpStatusCode.OK,
                            headers = headersOf(HttpHeaders.ContentType, "application/json")
                        )
                    } else if (input == "last") {
                        respond(
                            content = """{"answer": "Last memory text"}""",
                            status = HttpStatusCode.OK,
                            headers = headersOf(HttpHeaders.ContentType, "application/json")
                        )
                    } else if (input == "undo") {
                        respond(
                            content = """{"answer": "Successfully undone"}""",
                            status = HttpStatusCode.OK,
                            headers = headersOf(HttpHeaders.ContentType, "application/json")
                        )
                    } else {
                        respond(
                            content = """{"error": "Unknown command $command, input $input"}""",
                            status = HttpStatusCode.BadRequest,
                            headers = headersOf(HttpHeaders.ContentType, "application/json")
                        )
                    }
                }
                "/mind-cache-primary/embed" -> {
                    val action = json["action"]?.jsonPrimitive?.content
                    
                    when (action) {
                        "contextQuestions" -> respond(
                            content = """{"questions": ["Who?", "When?"]}""",
                            status = HttpStatusCode.OK,
                            headers = headersOf(HttpHeaders.ContentType, "application/json")
                        )
                        "test" -> respond(
                            content = """{"enhanced_text": "Enhanced text", "id": "123"}""",
                            status = HttpStatusCode.OK,
                            headers = headersOf(HttpHeaders.ContentType, "application/json")
                        )
                        "testtags" -> respond(
                            content = """{"tags": ["tag1", "tag2"]}""",
                            status = HttpStatusCode.OK,
                            headers = headersOf(HttpHeaders.ContentType, "application/json")
                        )
                        else -> respond(
                            content = """{}""",
                            status = HttpStatusCode.OK,
                            headers = headersOf(HttpHeaders.ContentType, "application/json")
                        )
                    }
                }
                else -> respond(
                    content = """{"error": "Not Found"}""",
                    status = HttpStatusCode.NotFound,
                    headers = headersOf(HttpHeaders.ContentType, "application/json")
                )
            }
        }
        apiClient = MemoryApiClient("http://localhost:8080/mind-cache-primary", mockEngine)
        serverWrapper = MCPServerTestWrapper { createServer(apiClient) }
        serverWrapper.start()
    }

    @AfterEach
    fun tearDown() {
        serverWrapper.close()
        apiClient.close()
    }

    @Test
    fun testAskMemory() {
        runBlocking {
            val arguments = buildJsonObject {
                put("question", "What is the capital of France?")
                put("memorySpaceId", "base123")
                put("forceQuestion", true)
            }
            val response = serverWrapper.callTool("ask_memory", arguments)
            val result = response["result"]?.jsonObject
            assertThat(result).isNotNull()
            
            val content = result?.get("content")?.jsonArray?.get(0)?.jsonObject?.get("text")?.jsonPrimitive?.content
            assertThat(content).isNotNull()
            val output = Json.decodeFromString<JsonObject>(content!!)
            assertThat(output["answer"]?.jsonPrimitive?.content).isEqualTo("The capital of France is Paris.")
        }
    }

    @Test
    fun testStoreMemory() {
        runBlocking {
            val arguments = buildJsonObject {
                put("text", "Remember to buy milk")
                put("memorySpaceId", "base123")
            }
            val response = serverWrapper.callTool("store_memory", arguments)
            val result = response["result"]?.jsonObject
            val content = result?.get("content")?.jsonArray?.get(0)?.jsonObject?.get("text")?.jsonPrimitive?.content
            val output = Json.decodeFromString<JsonObject>(content!!)
            assertThat(output["stored"]?.jsonPrimitive?.boolean).isTrue()
            assertThat(output["message"]?.jsonPrimitive?.content).isEqualTo("Remember to buy milk")
        }
    }

    @Test
    fun testPreviewMemoryUpdate() {
        runBlocking {
            val arguments = buildJsonObject {
                put("instruction", "Change milk to bread")
                put("memorySpaceId", "base123")
            }
            val response = serverWrapper.callTool("preview_memory_update", arguments)
            val result = response["result"]?.jsonObject
            val content = result?.get("content")?.jsonArray?.get(0)?.jsonObject?.get("text")?.jsonPrimitive?.content
            val output = Json.decodeFromString<JsonObject>(content!!)
            assertThat(output["preview"]?.jsonPrimitive?.content).contains("Would update record 123")
        }
    }

    @Test
    fun testApplyMemoryUpdateWithoutConfirmFails() {
        runBlocking {
            val arguments = buildJsonObject {
                put("instruction", "Change milk to bread")
                put("memorySpaceId", "base123")
                put("confirm", false)
            }
            val response = serverWrapper.callTool("apply_memory_update", arguments)
            val result = response["result"]?.jsonObject
            assertThat(result?.get("isError")?.jsonPrimitive?.boolean).isTrue()
        }
    }

    @Test
    fun testApplyMemoryUpdateWithConfirmSucceeds() {
        runBlocking {
            val arguments = buildJsonObject {
                put("instruction", "Change milk to bread")
                put("memorySpaceId", "base123")
                put("confirm", true)
            }
            val response = serverWrapper.callTool("apply_memory_update", arguments)
            val result = response["result"]?.jsonObject
            val content = result?.get("content")?.jsonArray?.get(0)?.jsonObject?.get("text")?.jsonPrimitive?.content
            val output = Json.decodeFromString<JsonObject>(content!!)
            assertThat(output["updated"]?.jsonPrimitive?.boolean).isTrue()
        }
    }

    @Test
    fun testGetLastMemory() {
        runBlocking {
            val arguments = buildJsonObject {
                put("memorySpaceId", "base123")
            }
            val response = serverWrapper.callTool("get_last_memory", arguments)
            val result = response["result"]?.jsonObject
            val content = result?.get("content")?.jsonArray?.get(0)?.jsonObject?.get("text")?.jsonPrimitive?.content
            val output = Json.decodeFromString<JsonObject>(content!!)
            assertThat(output["memory"]?.jsonPrimitive?.content).isEqualTo("Last memory text")
        }
    }

    @Test
    fun testUndoLastMemoryWithConfirm() {
        runBlocking {
            val arguments = buildJsonObject {
                put("memorySpaceId", "base123")
                put("confirm", true)
            }
            val response = serverWrapper.callTool("undo_last_memory", arguments)
            val result = response["result"]?.jsonObject
            val content = result?.get("content")?.jsonArray?.get(0)?.jsonObject?.get("text")?.jsonPrimitive?.content
            val output = Json.decodeFromString<JsonObject>(content!!)
            assertThat(output["success"]?.jsonPrimitive?.boolean).isTrue()
            assertThat(output["message"]?.jsonPrimitive?.content).isEqualTo("Successfully undone")
        }
    }

    @Test
    fun testInspectMemoryRetrieval() {
        runBlocking {
            val arguments = buildJsonObject {
                put("question", "Find milk")
                put("memorySpaceId", "base123")
            }
            val response = serverWrapper.callTool("inspect_memory_retrieval", arguments)
            val result = response["result"]?.jsonObject
            val content = result?.get("content")?.jsonArray?.get(0)?.jsonObject?.get("text")?.jsonPrimitive?.content
            val output = Json.decodeFromString<JsonObject>(content!!)
            assertThat(output["records"]?.jsonArray).isNotEmpty()
        }
    }

    @Test
    fun testEvaluateMemoryAnswer() {
        runBlocking {
            val arguments = buildJsonObject {
                put("question", "Where is Paris?")
                put("rubric", "Accuracy")
                put("memorySpaceId", "base123")
            }
            val response = serverWrapper.callTool("evaluate_memory_answer", arguments)
            val result = response["result"]?.jsonObject
            val content = result?.get("content")?.jsonArray?.get(0)?.jsonObject?.get("text")?.jsonPrimitive?.content
            val output = Json.decodeFromString<JsonObject>(content!!)
            assertThat(output["rating"]?.jsonPrimitive?.double).isEqualTo(5.0)
        }
    }

    @Test
    fun testGenerateEmbeddingContextQuestions() {
        runBlocking {
            val arguments = buildJsonObject {
                put("recordText", "Some text")
                put("recordCreatedTime", "2024-01-01T00:00:00Z")
                put("airtableUrl", "http://airtable.com/rec123")
            }
            val response = serverWrapper.callTool("generate_embedding_context_questions", arguments)
            val result = response["result"]?.jsonObject
            val content = result?.get("content")?.jsonArray?.get(0)?.jsonObject?.get("text")?.jsonPrimitive?.content
            val output = Json.decodeFromString<JsonObject>(content!!)
            assertThat(output["questions"]?.jsonArray).isNotEmpty()
        }
    }
}
