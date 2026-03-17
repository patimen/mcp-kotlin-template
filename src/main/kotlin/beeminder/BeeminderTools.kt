package com.ame.beeminder

import com.ame.getSchema
import io.modelcontextprotocol.kotlin.sdk.*
import io.modelcontextprotocol.kotlin.sdk.server.RegisteredTool
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.decodeFromJsonElement
import kotlinx.serialization.json.encodeToJsonElement
import sh.ondr.koja.JsonSchema

// We will use a global client for now, which will be initialized in createServer
lateinit var beeminderClient: BeeminderApiClient

@JsonSchema
@Serializable
data class GetGoalSchema(
    /** The slug identifier for the goal. */
    val goalSlug: String,
    /** Whether to include datapoints in the response. */
    val datapoints: Boolean = false
)

val getGoalTool = RegisteredTool(
    tool = Tool(
        "get_goal", "Returns information about a specific goal.", Tool.Input(
            properties = getSchema<GetGoalSchema>()
        )
    )
) { request ->
    val args: GetGoalSchema = Json.decodeFromJsonElement(request.arguments)
    val goalJson = beeminderClient.getGoalS(args.goalSlug, args.datapoints)
    CallToolResult(content = listOf(TextContent(goalJson)))
}

val listGoalsTool = RegisteredTool(
    tool = Tool(
        "list_goals", "Returns all goals for the current user that is best presented in a table.", Tool.Input(
            properties = Json.decodeFromString("{}")
        )
    )
) { _ ->
    val goalsJson = beeminderClient.getAllGoalsS()
    CallToolResult(content = listOf(TextContent(goalsJson)))
}

val getArchivedGoalsTool = RegisteredTool(
    tool = Tool(
        "get_archived_goals", "Returns all archived goals for the current user that is best presented in a table.", Tool.Input(
            properties = Json.decodeFromString("{}")
        )
    )
) { _ ->
    val goalsJson = beeminderClient.getArchivedGoalsS()
    CallToolResult(content = listOf(TextContent(goalsJson)))
}

@JsonSchema
@Serializable
data class CreateGoalSchema(
    /** The data required to create the goal as a map of key-value pairs. 
     * common keys: slug, title, goal_type, goalval, rate, runits.
     * Note that exactly two out of three of goaldate, goalval, and rate are required.
     */
    val goalData: Map<String, String>
)

val createGoalTool = RegisteredTool(
    tool = Tool(
        "create_goal", "Creates a new Beeminder goal.", Tool.Input(
            properties = getSchema<CreateGoalSchema>()
        )
    )
) { request ->
    val args: CreateGoalSchema = Json.decodeFromJsonElement(request.arguments)
    val goalJson = beeminderClient.createGoalS(args.goalData)
    CallToolResult(content = listOf(TextContent(goalJson)))
}

@JsonSchema
@Serializable
data class GetDatapointsSchema(
    /** The slug identifier for the goal. */
    val goalSlug: String,
    /** Attribute to sort on, descending. Defaults to id. */
    val sort: String? = null,
    /** Limit results to count number of datapoints. */
    val count: Int? = null,
    /** Page number for pagination (1-indexed). */
    val page: Int? = null,
    /** Number of results per page. Default 25. */
    val per: Int? = null
)

val getDatapointsTool = RegisteredTool(
    tool = Tool(
        "get_datapoints", "Returns all datapoints for a specific goal that is best presented in a table.", Tool.Input(
            properties = getSchema<GetDatapointsSchema>()
        )
    )
) { request ->
    val args: GetDatapointsSchema = Json.decodeFromJsonElement(request.arguments)
    val datapointsJson = beeminderClient.getDatapointsS(args.goalSlug, args.sort, args.count, args.page, args.per)
    CallToolResult(content = listOf(TextContent(datapointsJson)))
}

@JsonSchema
@Serializable
data class CreateDatapointSchema(
    /** The slug identifier for the goal. */
    val goalSlug: String,
    /** The value for the datapoint. */
    val value: Double,
    /** Unix timestamp for the datapoint. */
    val timestamp: Long? = null,
    /** Date stamp (YYYYMMDD format). */
    val daystamp: String? = null,
    /** Comment for the datapoint. */
    val comment: String? = null,
    /** Unique identifier for this datapoint. */
    val requestid: String? = null
)

val createDatapointTool = RegisteredTool(
    tool = Tool(
        "create_datapoint", "Creates a new datapoint for a goal.", Tool.Input(
            properties = getSchema<CreateDatapointSchema>()
        )
    )
) { request ->
    val args: CreateDatapointSchema = Json.decodeFromJsonElement(request.arguments)
    val datapointJson = beeminderClient.createDatapointS(args.goalSlug, args.value, args.timestamp, args.daystamp, args.comment, args.requestid)
    CallToolResult(content = listOf(TextContent(datapointJson)))
}

@JsonSchema
@Serializable
data class CreateMultipleDatapointsSchema(
    /** The slug identifier for the goal. */
    val goalSlug: String,
    /** List of datapoint objects to create, as maps of key-value pairs. Keys: value, timestamp, daystamp, comment, requestid. */
    val datapoints: List<Map<String, String>>
)

val createMultipleDatapointsTool = RegisteredTool(
    tool = Tool(
        "create_multiple_datapoints", "Creates multiple datapoints for a goal.", Tool.Input(
            properties = getSchema<CreateMultipleDatapointsSchema>()
        )
    )
) { request ->
    val args: CreateMultipleDatapointsSchema = Json.decodeFromJsonElement(request.arguments)
    val result = beeminderClient.createMultipleDatapoints(args.goalSlug, args.datapoints)
    CallToolResult(content = listOf(TextContent(result.toString())))
}

@JsonSchema
@Serializable
data class DeleteDatapointSchema(
    /** The slug identifier for the goal. */
    val goalSlug: String,
    /** The ID of the datapoint to delete. */
    val datapointId: String
)

val deleteDatapointTool = RegisteredTool(
    tool = Tool(
        "delete_datapoint", "Deletes a datapoint.", Tool.Input(
            properties = getSchema<DeleteDatapointSchema>()
        )
    )
) { request ->
    val args: DeleteDatapointSchema = Json.decodeFromJsonElement(request.arguments)
    val datapointJson = beeminderClient.deleteDatapointS(args.goalSlug, args.datapointId)
    CallToolResult(content = listOf(TextContent(datapointJson)))
}

val getUserTool = RegisteredTool(
    tool = Tool(
        "get_user", "Returns information about the current user.", Tool.Input(
            properties = Json.decodeFromString("{}")
        )
    )
) { _ ->
    val userJson = beeminderClient.getUserS()
    CallToolResult(content = listOf(TextContent(userJson)))
}

@JsonSchema
@Serializable
data class UpdateGoalSchema(
    /** The slug identifier for the goal. */
    val goalSlug: String,
    /** The data to update the goal with as a map of key-value pairs. Keys: title, rate, goalval, goal_type, runits, etc. */
    val updateData: Map<String, String>
)

val updateGoalTool = RegisteredTool(
    tool = Tool(
        "update_goal", "Updates an existing Beeminder goal.", Tool.Input(
            properties = getSchema<UpdateGoalSchema>()
        )
    )
) { request ->
    val args: UpdateGoalSchema = Json.decodeFromJsonElement(request.arguments)
    val goalJson = beeminderClient.updateGoalS(args.goalSlug, args.updateData)
    CallToolResult(content = listOf(TextContent(goalJson)))
}

@JsonSchema
@Serializable
data class DeleteGoalSchema(
    /** The slug identifier for the goal. */
    val goalSlug: String
)

val deleteGoalTool = RegisteredTool(
    tool = Tool(
        "delete_goal", "Deletes a Beeminder goal.", Tool.Input(
            properties = getSchema<DeleteGoalSchema>()
        )
    )
) { request ->
    val args: DeleteGoalSchema = Json.decodeFromJsonElement(request.arguments)
    val success = beeminderClient.deleteGoal(args.goalSlug)
    val message = if (success) "Goal deleted successfully" else "Failed to delete goal"
    CallToolResult(content = listOf(TextContent("{\"status\": \"${if (success) "success" else "error"}\", \"message\": \"$message\"}")))
}
