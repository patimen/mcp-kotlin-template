package com.ame

import com.ame.beeminder.*
import io.ktor.client.engine.mock.*
import io.ktor.http.*
import io.ktor.utils.io.*
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.*
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.assertj.core.api.Assertions.assertThat
import java.io.File

class BeeminderTests {
    private lateinit var serverWrapper: MCPServerTestWrapper

    @BeforeEach
    fun setUp() {
        // We need to set environment variables for the server to start
        // In a real test we might want to mock the BeeminderApiClient
        // But for now let's just use the wrapper and see if it starts.
        // We'll use dummy values.
        System.setProperty("BEEMINDER_API_KEY", "dummy_key")
        System.setProperty("BEEMINDER_USERNAME", "dummy_user")
        
        // Since createServer reads from System.getenv, we might need to mock it or 
        // rely on the fact that we can't easily change env vars in JVM.
        // Let's modify createServer to check both env and properties for tests.
        
        serverWrapper = MCPServerTestWrapper(::createServer)
        serverWrapper.start()
    }

    @AfterEach
    fun tearDown() {
        serverWrapper.close()
    }

    @Test
    fun testListTools() {
        runBlocking {
            val listToolsResponse = serverWrapper.listTools()
            val result = listToolsResponse["result"]?.jsonObject
            assertThat(result).isNotNull()
            val tools = result?.get("tools") as? JsonArray
            assertThat(tools).isNotNull()
            val toolNames = tools?.map { it.jsonObject["name"]?.jsonPrimitive?.content }
            assertThat(toolNames).contains("get_goal", "list_goals", "create_datapoint")
        }
    }

    @Test
    fun testGetInstructionsPrompt() {
        runBlocking {
            val getPromptResponse = serverWrapper.getPrompt("beeminder_instructions", buildJsonObject {})
            val result = getPromptResponse["result"]?.jsonObject
            assertThat(result).isNotNull()
            val messages = result?.get("messages") as? JsonArray
            assertThat(messages).isNotNull().isNotEmpty()
            val text = messages?.get(0)?.jsonObject?.get("content")?.jsonObject?.get("text")?.jsonPrimitive?.content
            assertThat(text).contains("Beeminder is a tool for overcoming akrasia")
        }
    }
}
