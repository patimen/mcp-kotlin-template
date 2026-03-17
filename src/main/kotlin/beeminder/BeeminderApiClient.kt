package com.ame.beeminder

import io.ktor.client.*
import io.ktor.client.call.*
import io.ktor.client.plugins.*
import io.ktor.client.plugins.contentnegotiation.*
import io.ktor.client.request.*
import io.ktor.client.statement.*
import io.ktor.http.*
import io.ktor.serialization.kotlinx.json.*
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject

class BeeminderApiClient(
    private val apiKey: String,
    private val defaultUser: String,
    baseUrl: String = "https://www.beeminder.com/api/v1/"
) {
    private val httpClient = HttpClient {
        defaultRequest {
            url(baseUrl)
            url.parameters.append("auth_token", apiKey)
        }
        install(ContentNegotiation) {
            json(Json {
                ignoreUnknownKeys = true
                prettyPrint = true
                encodeDefaults = true
            })
        }
    }

    suspend fun getGoal(goalSlug: String, datapoints: Boolean = false): BeeminderGoal {
        return httpClient.get("users/$defaultUser/goals/$goalSlug.json") {
            if (datapoints) {
                parameter("datapoints", "true")
            }
        }.body()
    }

    suspend fun getAllGoals(): List<BeeminderGoal> {
        return httpClient.get("users/$defaultUser/goals.json").body()
    }

    suspend fun getArchivedGoals(): List<BeeminderGoal> {
        return httpClient.get("users/$defaultUser/goals/archived.json").body()
    }

    suspend fun createGoal(goalData: Map<String, String>): BeeminderGoal {
        return httpClient.post("users/$defaultUser/goals.json") {
            contentType(ContentType.Application.Json)
            setBody(goalData)
        }.body()
    }

    suspend fun updateGoal(goalSlug: String, updateData: Map<String, String>): BeeminderGoal {
        return httpClient.put("users/$defaultUser/goals/$goalSlug.json") {
            contentType(ContentType.Application.Json)
            setBody(updateData)
        }.body()
    }

    suspend fun deleteGoal(goalSlug: String): Boolean {
        val response = httpClient.delete("users/$defaultUser/goals/$goalSlug.json")
        return response.status.isSuccess()
    }

    suspend fun getDatapoints(
        goalSlug: String,
        sort: String? = null,
        count: Int? = null,
        page: Int? = null,
        per: Int? = null
    ): List<BeeminderDatapoint> {
        return httpClient.get("users/$defaultUser/goals/$goalSlug/datapoints.json") {
            sort?.let { parameter("sort", it) }
            count?.let { parameter("count", it) }
            page?.let { parameter("page", it) }
            per?.let { parameter("per", it) }
        }.body()
    }

    suspend fun createDatapoint(
        goalSlug: String,
        value: Double,
        timestamp: Long? = null,
        daystamp: String? = null,
        comment: String? = null,
        requestid: String? = null
    ): BeeminderDatapoint {
        return httpClient.post("users/$defaultUser/goals/$goalSlug/datapoints.json") {
            contentType(ContentType.Application.Json)
            val data = mutableMapOf<String, String>()
            data["value"] = value.toString()
            timestamp?.let { data["timestamp"] = it.toString() }
            daystamp?.let { data["daystamp"] = it }
            comment?.let { data["comment"] = it }
            requestid?.let { data["requestid"] = it }
            setBody(data)
        }.body()
    }

    suspend fun createMultipleDatapoints(
        goalSlug: String,
        datapoints: List<Map<String, String>>
    ): JsonObject {
        return httpClient.post("users/$defaultUser/goals/$goalSlug/datapoints/create_all.json") {
            contentType(ContentType.Application.Json)
            setBody(mapOf("datapoints" to datapoints))
        }.body()
    }

    suspend fun getGoalS(goalSlug: String, datapoints: Boolean = false): String {
        return httpClient.get("users/$defaultUser/goals/$goalSlug.json") {
            if (datapoints) {
                parameter("datapoints", "true")
            }
        }.bodyAsText()
    }

    suspend fun getAllGoalsS(): String {
        return httpClient.get("users/$defaultUser/goals.json").bodyAsText()
    }

    suspend fun getArchivedGoalsS(): String {
        return httpClient.get("users/$defaultUser/goals/archived.json").bodyAsText()
    }

    suspend fun getDatapointsS(
        goalSlug: String,
        sort: String? = null,
        count: Int? = null,
        page: Int? = null,
        per: Int? = null
    ): String {
        return httpClient.get("users/$defaultUser/goals/$goalSlug/datapoints.json") {
            sort?.let { parameter("sort", it) }
            count?.let { parameter("count", it) }
            page?.let { parameter("page", it) }
            per?.let { parameter("per", it) }
        }.bodyAsText()
    }

    suspend fun getUserS(): String {
        return httpClient.get("users/$defaultUser.json").bodyAsText()
    }

    suspend fun createGoalS(goalData: Map<String, String>): String {
        return httpClient.post("users/$defaultUser/goals.json") {
            contentType(ContentType.Application.Json)
            setBody(goalData)
        }.bodyAsText()
    }

    suspend fun updateGoalS(goalSlug: String, updateData: Map<String, String>): String {
        return httpClient.put("users/$defaultUser/goals/$goalSlug.json") {
            contentType(ContentType.Application.Json)
            setBody(updateData)
        }.bodyAsText()
    }

    suspend fun createDatapointS(
        goalSlug: String,
        value: Double,
        timestamp: Long? = null,
        daystamp: String? = null,
        comment: String? = null,
        requestid: String? = null
    ): String {
        return httpClient.post("users/$defaultUser/goals/$goalSlug/datapoints.json") {
            contentType(ContentType.Application.Json)
            val data = mutableMapOf<String, String>()
            data["value"] = value.toString()
            timestamp?.let { data["timestamp"] = it.toString() }
            daystamp?.let { data["daystamp"] = it }
            comment?.let { data["comment"] = it }
            requestid?.let { data["requestid"] = it }
            setBody(data)
        }.bodyAsText()
    }

    suspend fun deleteDatapointS(goalSlug: String, datapointId: String): String {
        return httpClient.delete("users/$defaultUser/goals/$goalSlug/datapoints/$datapointId.json").bodyAsText()
    }

    suspend fun deleteDatapoint(goalSlug: String, datapointId: String): BeeminderDatapoint {
        return httpClient.delete("users/$defaultUser/goals/$goalSlug/datapoints/$datapointId.json").body()
    }

    suspend fun getUser(): BeeminderUser {
        return httpClient.get("users/$defaultUser.json").body()
    }

    fun close() {
        httpClient.close()
    }
}
