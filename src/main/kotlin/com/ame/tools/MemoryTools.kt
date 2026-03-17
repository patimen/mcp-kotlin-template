package com.ame.tools

import com.ame.client.MemoryApiClient
import com.ame.getSchema
import com.ame.models.*
import io.modelcontextprotocol.kotlin.sdk.*
import io.modelcontextprotocol.kotlin.sdk.server.RegisteredTool
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.decodeFromJsonElement
import kotlinx.serialization.json.encodeToJsonElement

fun createMemoryTools(apiClient: MemoryApiClient) = listOf(
    // 1. ask_memory
    RegisteredTool(
        tool = Tool(
            "ask_memory",
            "Ask a factual or recall-style question against stored memories.",
            Tool.Input(properties = getSchema<AskMemoryInput>())
        )
    ) { request ->
        val input: AskMemoryInput = Json.decodeFromJsonElement(request.arguments)
        val apiRequest = MemoryRequest(
            input = input.question,
            airtableBaseId = input.memorySpaceId,
            timeZone = input.timeZone,
            source = input.source,
            command = if (input.forceQuestion == true) "question" else null
        )
        val response = apiClient.postMemory(apiRequest)
        val output = AskMemoryOutput(
            answer = response.answer ?: "No answer received.",
            performance = response.performance,
            raw = if (input.includeDebug == true) response else null
        )
        CallToolResult(content = listOf(TextContent(Json.encodeToJsonElement(output).toString())))
    },

    // 2. store_memory
    RegisteredTool(
        tool = Tool(
            "store_memory",
            "Store a new memory or note.",
            Tool.Input(properties = getSchema<StoreMemoryInput>())
        )
    ) { request ->
        val input: StoreMemoryInput = Json.decodeFromJsonElement(request.arguments)
        val apiRequest = MemoryRequest(
            input = input.text,
            airtableBaseId = input.memorySpaceId,
            source = input.source,
            command = "input"
        )
        val response = apiClient.postMemory(apiRequest)
        // Normalize success: usually backend returns the input back or a confirmation message in 'answer'
        val stored = response.answer != null
        val output = StoreMemoryOutput(
            stored = stored,
            message = response.answer ?: "No response from backend.",
            performance = response.performance,
            raw = response
        )
        CallToolResult(content = listOf(TextContent(Json.encodeToJsonElement(output).toString())))
    },

    // 3. preview_memory_update
    RegisteredTool(
        tool = Tool(
            "preview_memory_update",
            "Preview an update to an existing memory without persisting changes.",
            Tool.Input(properties = getSchema<PreviewMemoryUpdateInput>())
        )
    ) { request ->
        val input: PreviewMemoryUpdateInput = Json.decodeFromJsonElement(request.arguments)
        val apiRequest = MemoryRequest(
            input = input.instruction,
            airtableBaseId = input.memorySpaceId,
            source = input.source,
            command = "testmodify"
        )
        val response = apiClient.postMemory(apiRequest)
        val answer = response.answer ?: ""
        val ambiguous = answer.contains("multiple", ignoreCase = true) || answer.contains("Which one", ignoreCase = true)
        val needsClarification = ambiguous || answer.contains("not found", ignoreCase = true) || answer.contains("specify", ignoreCase = true)
        
        val output = PreviewMemoryUpdateOutput(
            preview = answer,
            ambiguous = ambiguous,
            needsClarification = needsClarification,
            raw = response
        )
        CallToolResult(content = listOf(TextContent(Json.encodeToJsonElement(output).toString())))
    },

    // 4. apply_memory_update
    RegisteredTool(
        tool = Tool(
            "apply_memory_update",
            "Apply an update to an existing memory.",
            Tool.Input(properties = getSchema<ApplyMemoryUpdateInput>())
        )
    ) { request ->
        val input: ApplyMemoryUpdateInput = Json.decodeFromJsonElement(request.arguments)
        if (input.confirm != true) {
            return@RegisteredTool CallToolResult(
                content = listOf(TextContent("Error: Confirmation required to apply memory update.")),
                isError = true
            )
        }
        val apiRequest = MemoryRequest(
            input = input.instruction,
            airtableBaseId = input.memorySpaceId,
            source = input.source,
            command = "modify"
        )
        val response = apiClient.postMemory(apiRequest)
        val answer = response.answer ?: ""
        val needsClarification = answer.contains("multiple", ignoreCase = true) || answer.contains("specify", ignoreCase = true)
        val updated = !needsClarification && (answer.contains("updated", ignoreCase = true) || answer.contains("Modified", ignoreCase = true) || answer.contains("Success", ignoreCase = true))

        val output = ApplyMemoryUpdateOutput(
            updated = updated,
            message = answer,
            needsClarification = needsClarification,
            raw = response
        )
        CallToolResult(content = listOf(TextContent(Json.encodeToJsonElement(output).toString())))
    },

    // 5. get_last_memory
    RegisteredTool(
        tool = Tool(
            "get_last_memory",
            "Retrieve the most recently stored memory.",
            Tool.Input(properties = getSchema<GetLastMemoryInput>())
        )
    ) { request ->
        val input: GetLastMemoryInput = Json.decodeFromJsonElement(request.arguments)
        val apiRequest = MemoryRequest(
            input = "last",
            airtableBaseId = input.memorySpaceId
        )
        val response = apiClient.postMemory(apiRequest)
        val output = GetLastMemoryOutput(
            memory = response.answer ?: "No memory found.",
            raw = response
        )
        CallToolResult(content = listOf(TextContent(Json.encodeToJsonElement(output).toString())))
    },

    // 6. undo_last_memory
    RegisteredTool(
        tool = Tool(
            "undo_last_memory",
            "Remove the most recently stored memory.",
            Tool.Input(properties = getSchema<UndoLastMemoryInput>())
        )
    ) { request ->
        val input: UndoLastMemoryInput = Json.decodeFromJsonElement(request.arguments)
        if (input.confirm != true) {
            return@RegisteredTool CallToolResult(
                content = listOf(TextContent("Error: Confirmation required to undo last memory.")),
                isError = true
            )
        }
        val apiRequest = MemoryRequest(
            input = "undo",
            airtableBaseId = input.memorySpaceId
        )
        val response = apiClient.postMemory(apiRequest)
        val answer = response.answer ?: ""
        val success = answer.contains("undo", ignoreCase = true) || 
                      answer.contains("deleted", ignoreCase = true) || 
                      answer.contains("success", ignoreCase = true) || 
                      answer.contains("undone", ignoreCase = true) ||
                      answer.isNotBlank()
        
        val output = UndoLastMemoryOutput(
            success = success,
            message = if (answer.isBlank()) "Successfully undone." else answer,
            raw = response
        )
        CallToolResult(content = listOf(TextContent(Json.encodeToJsonElement(output).toString())))
    },

    // 7. inspect_memory_retrieval
    RegisteredTool(
        tool = Tool(
            "inspect_memory_retrieval",
            "Debug what records the service considered relevant to a question.",
            Tool.Input(properties = getSchema<InspectMemoryRetrievalInput>())
        )
    ) { request ->
        val input: InspectMemoryRetrievalInput = Json.decodeFromJsonElement(request.arguments)
        val apiRequest = MemoryRequest(
            input = input.question,
            airtableBaseId = input.memorySpaceId,
            timeZone = input.timeZone,
            command = "reltest"
        )
        val response = apiClient.postMemory(apiRequest)
        val output = InspectMemoryRetrievalOutput(
            records = response.records ?: emptyList(),
            metrics = response.metrics,
            questionMetadata = response.questionMetadata,
            raw = response
        )
        CallToolResult(content = listOf(TextContent(Json.encodeToJsonElement(output).toString())))
    },

    // 8. evaluate_memory_answer
    RegisteredTool(
        tool = Tool(
            "evaluate_memory_answer",
            "Ask a question and score the answer against a rubric.",
            Tool.Input(properties = getSchema<EvaluateMemoryAnswerInput>())
        )
    ) { request ->
        val input: EvaluateMemoryAnswerInput = Json.decodeFromJsonElement(request.arguments)
        val apiRequest = MemoryRequest(
            input = input.question,
            airtableBaseId = input.memorySpaceId,
            timeZone = input.timeZone,
            command = "testanswer",
            testInput = input.rubric
        )
        val response = apiClient.postMemory(apiRequest)
        val output = EvaluateMemoryAnswerOutput(
            question = response.question ?: input.question,
            answer = response.answer ?: "",
            rating = response.rating ?: 0.0,
            metadata = response.metadata,
            performance = response.performance,
            raw = response
        )
        CallToolResult(content = listOf(TextContent(Json.encodeToJsonElement(output).toString())))
    },

    // 9. generate_embedding_context_questions
    RegisteredTool(
        tool = Tool(
            "generate_embedding_context_questions",
            "Given a record payload, ask the service what clarifying questions would improve later retrieval.",
            Tool.Input(properties = getSchema<GenerateEmbeddingContextQuestionsInput>())
        )
    ) { request ->
        val input: GenerateEmbeddingContextQuestionsInput = Json.decodeFromJsonElement(request.arguments)
        val apiRequest = EmbedRequest(
            record_text = input.recordText,
            record_created_time = input.recordCreatedTime,
            airtable_url = input.airtableUrl,
            record_tags = input.recordTags,
            source = input.source,
            action = "contextQuestions"
        )
        val response = apiClient.postEmbed(apiRequest)
        val output = GenerateEmbeddingContextQuestionsOutput(
            questions = response.questions ?: emptyList(),
            performance = response.performance,
            raw = response
        )
        CallToolResult(content = listOf(TextContent(Json.encodeToJsonElement(output).toString())))
    },

    // 10. test_memory_embedding
    RegisteredTool(
        tool = Tool(
            "test_memory_embedding",
            "Preview how a record would be enriched, chunked, and prepared for embedding.",
            Tool.Input(properties = getSchema<TestMemoryEmbeddingInput>())
        )
    ) { request ->
        val input: TestMemoryEmbeddingInput = Json.decodeFromJsonElement(request.arguments)
        val apiRequest = EmbedRequest(
            record_text = input.recordText,
            record_created_time = input.recordCreatedTime,
            airtable_url = input.airtableUrl,
            record_tags = input.recordTags,
            source = input.source,
            action = "test"
        )
        val response = apiClient.postEmbed(apiRequest)
        val output = TestMemoryEmbeddingOutput(
            metadata = response.metadata,
            enhancedText = response.enhanced_text,
            chunks = response.chunks,
            id = response.id,
            expireAt = response.expire_at,
            performance = response.performance,
            raw = response
        )
        CallToolResult(content = listOf(TextContent(Json.encodeToJsonElement(output).toString())))
    },

    // 11. test_memory_tags
    RegisteredTool(
        tool = Tool(
            "test_memory_tags",
            "Preview inferred tags for a record.",
            Tool.Input(properties = getSchema<TestMemoryTagsInput>())
        )
    ) { request ->
        val input: TestMemoryTagsInput = Json.decodeFromJsonElement(request.arguments)
        val apiRequest = EmbedRequest(
            record_text = input.recordText,
            record_created_time = input.recordCreatedTime,
            airtable_url = input.airtableUrl,
            record_tags = input.recordTags,
            source = input.source,
            action = "testtags"
        )
        val response = apiClient.postEmbed(apiRequest)
        val output = TestMemoryTagsOutput(
            tags = response.tags ?: emptyList(),
            performance = response.performance,
            raw = response
        )
        CallToolResult(content = listOf(TextContent(Json.encodeToJsonElement(output).toString())))
    }
)
