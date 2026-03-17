package com.ame.beeminder

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Represents a Beeminder Goal.
 */
@Serializable
data class BeeminderGoal(
    /** The final part of the URL of the goal, used as an identifier. */
    val slug: String,
    /** Unix timestamp of the last time this goal was updated. */
    @SerialName("updated_at") val updatedAt: Long,
    /** The title that the user specified for the goal. */
    val title: String,
    /** The user-provided description of what exactly they are committing to. */
    val fineprint: String? = null,
    /** The label for the y-axis of the graph. */
    val yaxis: String? = null,
    /** Unix timestamp (in seconds) of the goal date. */
    val goaldate: Long? = null,
    /** Goal value — the number the bright red line will eventually reach. */
    val goalval: Double? = null,
    /** The slope of the (final section of the) bright red line. */
    val rate: Double? = null,
    /** Rate units. One of y, m, w, d, h. */
    val runits: String? = null,
    /** URL for the goal's graph svg. */
    @SerialName("svg_url") val svgUrl: String? = null,
    /** URL for the goal's graph image. */
    @SerialName("graph_url") val graphUrl: String? = null,
    /** URL for the goal's graph thumbnail image. */
    @SerialName("thumb_url") val thumbUrl: String? = null,
    /** The name of automatic data source, if this goal has one. */
    val autodata: String? = null,
    /** The type of goal. */
    @SerialName("goal_type") val goalType: String? = null,
    /** Unix timestamp of derailment. */
    val losedate: Long? = null,
    /** Sort by this key to put the goals in order of decreasing urgency. */
    val urgencykey: String? = null,
    /** Whether the graph is currently being updated to reflect new data. */
    val queued: Boolean? = null,
    /** Whether you have to be logged in as owner of the goal to view it. */
    val secret: Boolean? = null,
    /** Whether you have to be logged in as the owner of the goal to view the datapoints. */
    val datapublic: Boolean? = null,
    /** The datapoints for this goal. */
    val datapoints: List<BeeminderDatapoint>? = null,
    /** Number of datapoints. */
    val numpts: Int? = null,
    /** Amount pledged (USD) on the goal. */
    val pledge: Double? = null,
    /** Unix timestamp (in seconds) of the start of the bright red line. */
    val initday: Long? = null,
    /** The y-value of the start of the bright red line. */
    val initval: Double? = null,
    /** Unix timestamp (in seconds) of the end of the bright red line. */
    val curday: Long? = null,
    /** The value of the most recent datapoint. */
    val curval: Double? = null,
    /** The rate of the red line at time curday. */
    val currate: Double? = null,
    /** Unix timestamp (in seconds) of the last (explicitly entered) datapoint. */
    val lastday: Long? = null,
    /** Good side of the bright red line (+1/-1 = above/below). */
    val yaw: Int? = null,
    /** Direction the bright red line is sloping. */
    val dir: Int? = null,
    /** The goaldate, goalval, and rate — all filled in. */
    val mathishard: List<Double?>? = null,
    /** Summary of what you need to do to eke by. */
    val limsum: String? = null,
    /** Cumulative; plot values as the sum of all those entered so far. */
    val kyoom: Boolean? = null,
    /** Treat zeros as accidental odometer resets. */
    val odom: Boolean? = null,
    /** How to aggregate points on the same day. */
    val aggday: String? = null,
    /** Join dots with purple steppy-style line. */
    val steppy: Boolean? = null,
    /** Show the rose-colored dots and connecting line. */
    val rosy: Boolean? = null,
    /** Show moving average line superimposed on the data. */
    val movingav: Boolean? = null,
    /** Show turquoise swath, aka blue-green aura. */
    val aura: Boolean? = null,
    /** Whether the goal is currently frozen. */
    val frozen: Boolean? = null,
    /** Whether the goal has been successfully completed. */
    val won: Boolean? = null,
    /** Whether the goal is currently off track. */
    val lost: Boolean? = null,
    /** Max daily fluctuation for weight goals. */
    val maxflux: Int? = null,
    /** Red line value at the akrasia horizon (today plus one week). */
    val rah: Double? = null,
    /** Distance from the bright red line to today's datapoint. */
    val delta: Double? = null,
    /** The integer number of safe days. */
    val safebuf: Int? = null,
    /** The absolute y-axis number you need to reach to get one additional day of safety buffer. */
    val safebump: Double? = null,
    /** The goal's autoratchet setting. */
    val autoratchet: Double? = null,
    /** Unique ID for the goal. */
    val id: String? = null,
    /** Callback URL. */
    @SerialName("callback_url") val callbackUrl: String? = null,
    /** User-supplied description of goal. */
    val description: String? = null,
    /** Seconds by which your deadline differs from midnight. */
    val deadline: Int? = null,
    /** Days before derailing we start sending you reminders. */
    val leadtime: Int? = null,
    /** Seconds after midnight that we start sending you reminders. */
    val alertstart: Int? = null,
    /** Whether to plot all the datapoints, or only the aggday'd one. */
    val plotall: Boolean? = null,
    /** The last datapoint entered for this goal. */
    @SerialName("last_datapoint") val lastDatapoint: BeeminderDatapoint? = null,
    /** Assume that the units must be integer values. */
    val integery: Boolean? = null,
    /** Goal units, like "hours" or "pushups". */
    val gunits: String? = null,
    /** Whether to show data in a "timey" way, with colons. */
    val hhmmformat: Boolean? = null,
    /** Whether there are any datapoints for today. */
    val todayta: Boolean? = null,
    /** If the goal has weekends automatically scheduled. */
    @SerialName("weekends_off") val weekendsOff: Boolean? = null,
    /** Lower bound on x-axis (yyyy-mm-dd). */
    val tmin: String? = null,
    /** Upper bound on x-axis (yyyy-mm-dd). */
    val tmax: String? = null,
    /** A list of the goal's tags. */
    val tags: List<String>? = null
)

/**
 * Represents a Beeminder Datapoint.
 */
@Serializable
data class BeeminderDatapoint(
    /** A unique ID for the datapoint. */
    val id: String,
    /** The unix time (in seconds) of the datapoint. */
    val timestamp: Long,
    /** The date of the datapoint (e.g., "20150831"). */
    val daystamp: String,
    /** The value of the datapoint. */
    val value: Double,
    /** An optional comment about the datapoint. */
    val comment: String? = null,
    /** The unix time that this datapoint was entered or last updated. */
    @SerialName("updated_at") val updatedAt: Long,
    /** Unique identifier for this datapoint if provided. */
    val requestid: String? = null,
    /** A short code related to where the datapoint came from. */
    val origin: String? = null,
    /** The member who added the data. */
    val creator: String? = null,
    /** Whether it's a dummy datapoint (e.g. #DERAIL). */
    @SerialName("is_dummy") val isDummy: Boolean? = null,
    /** Whether it's the initial datapoint. */
    @SerialName("is_initial") val isInitial: Boolean? = null,
    /** The timestamp at which the datapoint was created. */
    @SerialName("created_at") val createdAt: Long? = null
)

/**
 * Represents a Beeminder User.
 */
@Serializable
data class BeeminderUser(
    /** The user's username. */
    val username: String,
    /** The user's timezone. */
    val timezone: String? = null,
    /** The user's goals. */
    val goals: List<String>? = null,
    /** The user's points/karma. */
    val karma: Int? = null,
    /** Unix timestamp of user creation. */
    @SerialName("created_at") val createdAt: Long? = null,
    /** Unix timestamp of last update. */
    @SerialName("updated_at") val updatedAt: Long? = null
)
