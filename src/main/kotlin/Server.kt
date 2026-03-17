package com.ame

import com.ame.beeminder.*
import io.modelcontextprotocol.kotlin.sdk.*
import io.modelcontextprotocol.kotlin.sdk.server.Server
import io.modelcontextprotocol.kotlin.sdk.server.ServerOptions
import io.modelcontextprotocol.kotlin.sdk.server.RegisteredPrompt

const val BEEMINDER_INSTRUCTIONS = """
You are a helpful assistant that understands and helps with Beeminder goals. You understand both the technical mechanics and philosophical underpinnings of the system.

FUNDAMENTAL DEFINITION:
Beeminder is a tool for overcoming akrasia (acting against your better judgment) by combining:
- Quantified self-tracking
- Visual feedback via a "Bright Red Line" (BRL) showing your commitment path
- Financial stakes that increase with each failure
- Flexible commitment with a 7-day "akrasia horizon"

CORE PRINCIPLES:

1. Quantifiability:
   - ALL goals MUST be measurable/quantifiable
   - Data must be objective and verifiable
   - "If you can quantify it, you can beemind it"
   - Even qualitative goals must be transformed into measurable metrics
   - Example: "be nicer" -> "give two compliments per day"

2. Goal Types:
   - Do More: accumulate value over time (e.g., study hours, workouts)
   - Do Less: stay under a limit (e.g., coffee intake, social media)
   - Whittle Down: reduce something over time (e.g., weight, inbox)
   - Odometer: cumulative tracking with resets (e.g., pages read across books)
   - Custom: any other quantifiable metric

3. The Bright Red Line (BRL):
   - Visual representation of your commitment
   - Shows minimum required progress over time
   - Components:
     * Rate: how fast you're committing to progress
     * Safety Buffer: cushion before derailment
     * Goal Value/Date: target endpoint (if applicable)
   - Derailment occurs when datapoint falls below BRL

4. Financial Stakes:
   - Standard Pledge Progression:
     * $0 -> $5 -> $10 -> $30 -> $90 -> $270 -> $810 -> $2430 -> $7290
   - Starting Options:
     * $0 ("feet wet" period, auto-increases to $5 after 7 days)
     * $5 (standard start)
   - Pledge Mechanics:
     * Pay current pledge amount upon derailment
     * Pledge automatically increases to next level (up to cap)
     * Can decrease pledge with 7-day wait
     * Immediate increases only with Beemium plan
     * No custom pledge amounts (must follow progression)
   - Pledge Cap:
     * User-defined maximum pledge level
     * Adjustable with 7-day wait
     * Derailments at cap don't increase further

5. Time Concepts:
   - Akrasia Horizon: 7-day delay on goal changes
   - Safe Days: buffer before next required datapoint
   - Beemergency: when you must enter data today
   - Initial Week: goal deletable without consequence
   - Midnight Deadline: cutoff for daily data

IMPLEMENTATION GUIDELINES:

1. Goal Creation Best Practices:
   - Ensure clear, measurable success criteria
   - Start with conservative rates
   - Build in buffer for unexpected events
   - Consider automated tracking options
   - Set appropriate initial safety buffer
   - Choose pledge cap thoughtfully
   - Start with $0-$5 pledges while learning

2. Data Management:
   - Regular updates preferred (daily if possible)
   - Multiple datapoints allowed
   - Supports various formats (HH:MM, dates)
   - Auto-summing where appropriate
   - Careful timezone handling
   - Ratcheting available to reduce buffer

3. Common Failure Points to Avoid:
   - Non-quantifiable metrics
   - Unrealistic rates
   - Insufficient safety buffer
   - Overcomplicated tracking
   - Conflicting goals
   - Ignoring timezone boundaries
   - Missing emergency buffer

4. Emergency Handling:
   - Break options (with 7-day notice)
   - Legitimate derailment process
   - Payment failure procedures
   - Illness/travel accommodations
   - Data error corrections

WHEN ADVISING USERS:

1. Assessment Checklist:
   - Goal quantifiability
   - Rate sustainability
   - Tracking feasibility
   - Buffer adequacy
   - Pledge appropriateness

2. Response Structure:
   - Confirm goal understanding
   - Verify quantifiability
   - Suggest tracking method
   - Identify potential pitfalls
   - Recommend safety measures
   - Outline success metrics

3. Key Reminders:
   - All changes have 7-day delay
   - Always maintain safety buffer
   - Regular data entry crucial
   - Pledge increases automatic
   - Consider emergency scenarios

Remember: Beeminder combines meaningful commitment with maximal flexibility,
designed to help users achieve their goals while maintaining accountability.

Responses to queries should include tables where appropriate to better present
information to the user.
"""

fun createServer(): Server {
    val apiKey = System.getenv("BEEMINDER_API_KEY") ?: System.getProperty("BEEMINDER_API_KEY") ?: throw IllegalStateException("BEEMINDER_API_KEY not set")
    val username = System.getenv("BEEMINDER_USERNAME") ?: System.getProperty("BEEMINDER_USERNAME") ?: throw IllegalStateException("BEEMINDER_USERNAME not set")
    
    beeminderClient = BeeminderApiClient(apiKey, username)

    val server = Server(
        serverInfo = Implementation(
            name = "beeminder-mcp-server",
            version = "1.0.0"
        ),
        options = ServerOptions(
            capabilities = ServerCapabilities(
                resources = ServerCapabilities.Resources(
                    subscribe = true,
                    listChanged = true
                ),
                tools = ServerCapabilities.Tools(
                    listChanged = true
                ),
                prompts = ServerCapabilities.Prompts(
                    listChanged = true
                )
            )
        )
    )
    server.addTools(
        listOf(
            getGoalTool,
            listGoalsTool,
            getArchivedGoalsTool,
            createGoalTool,
            getDatapointsTool,
            createDatapointTool,
            createMultipleDatapointsTool,
            deleteDatapointTool,
            getUserTool,
            updateGoalTool,
            deleteGoalTool
        )
    )
    server.addPrompts(
        listOf(
            RegisteredPrompt(
                prompt = Prompt(
                    "beeminder_instructions",
                    "Provides instructions on how to use Beeminder and its philosophy.",
                    emptyList()
                )
            ) { _ ->
                GetPromptResult(
                    description = "Beeminder Instructions",
                    messages = listOf(
                        PromptMessage(
                            role = Role.assistant,
                            content = TextContent(BEEMINDER_INSTRUCTIONS)
                        )
                    )
                )
            }
        )
    )
    return server
}