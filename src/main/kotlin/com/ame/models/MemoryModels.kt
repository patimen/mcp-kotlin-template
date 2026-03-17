package com.ame.models

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonObject
import sh.ondr.koja.JsonSchema

// --- API Models ---

/**
 * Request for the main memory endpoint.
 */
@Serializable
data class MemoryRequest(
    val input: String,
    val airtableBaseId: String,
    val source: String? = null,
    val command: String? = null,
    val timeZone: String? = null,
    val testInput: String? = null,
    val day: Int? = null
)

/**
 * Common response fields for memory operations.
 */
@Serializable
data class MemoryResponse(
    val answer: String? = null,
    val performance: List<JsonObject>? = null,
    val questionMetadata: JsonObject? = null,
    val records: List<JsonObject>? = null,
    val metrics: JsonObject? = null,
    val question: String? = null,
    val rating: Double? = null,
    val metadata: JsonObject? = null
)

/**
 * Request for the embed endpoint.
 */
@Serializable
data class EmbedRequest(
    val record_text: String? = null,
    val record_tags: String? = null,
    val record_created_time: String? = null,
    val airtable_url: String? = null,
    val action: String? = null,
    val deleted: Boolean? = null,
    val source: String? = null
)

/**
 * Common response fields for embed operations.
 */
@Serializable
data class EmbedResponse(
    val performance: List<JsonObject>? = null,
    val metadata: JsonObject? = null,
    val enhanced_text: String? = null,
    val chunks: List<JsonObject>? = null,
    val id: String? = null,
    val expire_at: String? = null,
    val questions: List<String>? = null,
    val tags: List<String>? = null
)

// --- MCP Tool Input/Output Models ---

/**
 * Input for ask_memory tool.
 * @property question Factual or recall-style question
 * @property memorySpaceId Airtable base ID
 * @property timeZone User's timezone
 * @property source Source identifier
 * @property includeDebug If true, includes raw response
 * @property forceQuestion If true, forces question command
 */
@JsonSchema
@Serializable
data class AskMemoryInput(
    val question: String,
    val memorySpaceId: String = "appEXi3CtgFGWq4gd",
    val timeZone: String? = null,
    val source: String? = null,
    val includeDebug: Boolean? = false,
    val forceQuestion: Boolean? = false
)

/**
 * Output for ask_memory tool.
 * @property answer The answer from memory
 * @property performance Performance metrics
 * @property raw Raw response for debugging
 */
@Serializable
data class AskMemoryOutput(
    val answer: String,
    val performance: List<JsonObject>? = null,
    val raw: MemoryResponse? = null
)

/**
 * Input for store_memory tool.
 * @property text The memory or note to store
 * @property memorySpaceId Airtable base ID
 * @property source Source identifier
 */
@JsonSchema
@Serializable
data class StoreMemoryInput(
    val text: String,
    val memorySpaceId: String,
    val source: String? = null
)

/**
 * Output for store_memory tool.
 * @property stored Whether the memory was successfully stored
 * @property message Feedback message
 * @property performance Performance metrics
 * @property raw Raw response for debugging
 */
@Serializable
data class StoreMemoryOutput(
    val stored: Boolean,
    val message: String,
    val performance: List<JsonObject>? = null,
    val raw: MemoryResponse? = null
)

/**
 * Input for preview_memory_update tool.
 * @property instruction Update instruction
 * @property memorySpaceId Airtable base ID
 * @property source Source identifier
 */
@JsonSchema
@Serializable
data class PreviewMemoryUpdateInput(
    val instruction: String,
    val memorySpaceId: String,
    val source: String? = null
)

/**
 * Output for preview_memory_update tool.
 * @property preview Preview of the changes
 * @property ambiguous True if the instruction matches multiple records
 * @property needsClarification True if the service needs more details
 * @property raw Raw response for debugging
 */
@Serializable
data class PreviewMemoryUpdateOutput(
    val preview: String,
    val ambiguous: Boolean,
    val needsClarification: Boolean,
    val raw: MemoryResponse? = null
)

/**
 * Input for apply_memory_update tool.
 * @property instruction Update instruction
 * @property memorySpaceId Airtable base ID
 * @property confirm Must be true to proceed
 * @property source Source identifier
 */
@JsonSchema
@Serializable
data class ApplyMemoryUpdateInput(
    val instruction: String,
    val memorySpaceId: String,
    val confirm: Boolean,
    val source: String? = null
)

/**
 * Output for apply_memory_update tool.
 * @property updated True if updated successfully
 * @property message Feedback message
 * @property needsClarification True if more details are needed
 * @property raw Raw response for debugging
 */
@Serializable
data class ApplyMemoryUpdateOutput(
    val updated: Boolean,
    val message: String,
    val needsClarification: Boolean,
    val raw: MemoryResponse? = null
)

/**
 * Input for get_last_memory tool.
 * @property memorySpaceId Airtable base ID
 */
@JsonSchema
@Serializable
data class GetLastMemoryInput(
    val memorySpaceId: String
)

/**
 * Output for get_last_memory tool.
 * @property memory The text of the last stored memory
 * @property raw Raw response for debugging
 */
@Serializable
data class GetLastMemoryOutput(
    val memory: String,
    val raw: MemoryResponse? = null
)

/**
 * Input for undo_last_memory tool.
 * @property memorySpaceId Airtable base ID
 * @property confirm Must be true to proceed
 */
@JsonSchema
@Serializable
data class UndoLastMemoryInput(
    val memorySpaceId: String,
    val confirm: Boolean
)

/**
 * Output for undo_last_memory tool.
 * @property success True if undone successfully
 * @property message Feedback message
 * @property raw Raw response for debugging
 */
@Serializable
data class UndoLastMemoryOutput(
    val success: Boolean,
    val message: String,
    val raw: MemoryResponse? = null
)

/**
 * Input for inspect_memory_retrieval tool.
 * @property question Question to check retrieval for
 * @property memorySpaceId Airtable base ID
 * @property timeZone User's timezone
 */
@JsonSchema
@Serializable
data class InspectMemoryRetrievalInput(
    val question: String,
    val memorySpaceId: String,
    val timeZone: String? = null
)

/**
 * Output for inspect_memory_retrieval tool.
 * @property records List of relevant records found
 * @property metrics Retrieval metrics
 * @property questionMetadata Metadata about the question processing
 * @property raw Raw response for debugging
 */
@Serializable
data class InspectMemoryRetrievalOutput(
    val records: List<JsonObject>,
    val metrics: JsonObject? = null,
    val questionMetadata: JsonObject? = null,
    val raw: MemoryResponse? = null
)

/**
 * Input for evaluate_memory_answer tool.
 * @property question Question to evaluate
 * @property rubric Grading rubric
 * @property memorySpaceId Airtable base ID
 * @property timeZone User's timezone
 */
@JsonSchema
@Serializable
data class EvaluateMemoryAnswerInput(
    val question: String,
    val rubric: String,
    val memorySpaceId: String,
    val timeZone: String? = null
)

/**
 * Output for evaluate_memory_answer tool.
 * @property question The question asked
 * @property answer The answer provided by memory
 * @property rating Score from evaluation
 * @property metadata Evaluation metadata
 * @property performance Performance metrics
 * @property raw Raw response for debugging
 */
@Serializable
data class EvaluateMemoryAnswerOutput(
    val question: String,
    val answer: String,
    val rating: Double,
    val metadata: JsonObject? = null,
    val performance: List<JsonObject>? = null,
    val raw: MemoryResponse? = null
)

/**
 * Input for generating context questions.
 * @property recordText Text of the record
 * @property recordCreatedTime ISO timestamp of creation
 * @property airtableUrl URL to the Airtable record
 * @property recordTags Existing tags
 * @property source Source identifier
 */
@JsonSchema
@Serializable
data class GenerateEmbeddingContextQuestionsInput(
    val recordText: String,
    val recordCreatedTime: String,
    val airtableUrl: String,
    val recordTags: String? = null,
    val source: String? = null
)

/**
 * Output for context questions.
 * @property questions List of clarifying questions
 * @property performance Performance metrics
 * @property raw Raw response for debugging
 */
@Serializable
data class GenerateEmbeddingContextQuestionsOutput(
    val questions: List<String>,
    val performance: List<JsonObject>? = null,
    val raw: EmbedResponse? = null
)

/**
 * Input for testing memory embedding.
 */
@JsonSchema
@Serializable
data class TestMemoryEmbeddingInput(
    val recordText: String,
    val recordCreatedTime: String,
    val airtableUrl: String,
    val recordTags: String? = null,
    val source: String? = null
)

/**
 * Output for testing memory embedding.
 * @property metadata Processing metadata
 * @property enhancedText Record text after enhancement
 * @property chunks Text chunks created
 * @property id Embedding ID
 * @property expireAt Expiration timestamp
 * @property performance Performance metrics
 * @property raw Raw response for debugging
 */
@Serializable
data class TestMemoryEmbeddingOutput(
    val metadata: JsonObject? = null,
    val enhancedText: String? = null,
    val chunks: List<JsonObject>? = null,
    val id: String? = null,
    val expireAt: String? = null,
    val performance: List<JsonObject>? = null,
    val raw: EmbedResponse? = null
)

/**
 * Input for testing memory tags.
 */
@JsonSchema
@Serializable
data class TestMemoryTagsInput(
    val recordText: String,
    val recordCreatedTime: String,
    val airtableUrl: String,
    val recordTags: String? = null,
    val source: String? = null
)

/**
 * Output for testing memory tags.
 * @property tags List of inferred tags
 * @property performance Performance metrics
 * @property raw Raw response for debugging
 */
@Serializable
data class TestMemoryTagsOutput(
    val tags: List<String>,
    val performance: List<JsonObject>? = null,
    val raw: EmbedResponse? = null
)
