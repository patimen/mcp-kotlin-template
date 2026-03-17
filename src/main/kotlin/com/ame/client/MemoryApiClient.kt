package com.ame.client

import com.ame.models.*
import io.ktor.client.*
import io.ktor.client.call.*
import io.ktor.client.engine.*
import io.ktor.client.plugins.*
import io.ktor.client.plugins.contentnegotiation.*
import io.ktor.client.request.*
import io.ktor.http.*
import io.ktor.serialization.kotlinx.json.*
import kotlinx.serialization.json.Json

class MemoryApiClient(private val baseUrl: String, engine: HttpClientEngine? = null) {
    private val httpClient = if (engine != null) HttpClient(engine) {
        configure()
    } else HttpClient {
        configure()
    }

    private fun HttpClientConfig<*>.configure() {
        defaultRequest {
            url(baseUrl)
            contentType(ContentType.Application.Json)
        }
        install(ContentNegotiation) {
            json(Json {
                ignoreUnknownKeys = true
                prettyPrint = true
                encodeDefaults = true
            })
        }
    }

    suspend fun postMemory(request: MemoryRequest): MemoryResponse {
        return httpClient.post {
            url(baseUrl)
            setBody(request)
        }.body()
    }

    suspend fun postEmbed(request: EmbedRequest): EmbedResponse {
        return httpClient.post {
            url(baseUrl)
            url {
                appendPathSegments("embed")
            }
            setBody(request)
        }.body()
    }

    fun close() {
        httpClient.close()
    }
}
