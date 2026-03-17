# Beeminder MCP Server

A Model Context Protocol (MCP) server for [Beeminder](https://www.beeminder.com/), written in Kotlin. This server allows LLMs to interact with your Beeminder goals, datapoints, and user information, while also providing context on Beeminder's philosophy and mechanics.

## Features

- **Goal Management**: List, create, update, and delete goals.
- **Datapoint Tracking**: Get, create (single or multiple), and delete datapoints for any goal.
- **User Info**: Retrieve current user details.
- **Beeminder Instructions**: A built-in prompt that provides the LLM with a deep understanding of Beeminder's core principles (Akrasia horizon, Bright Red Line, Pledge progression, etc.).

## Prerequisites

- **Java Development Kit (JDK)**: Version 21 or higher.
- **Gradle**: Used for building the project (the provided `gradlew` wrapper is recommended).
- **Beeminder API Key**: You can find your API key at [https://www.beeminder.com/api/v1/auth_token.json](https://www.beeminder.com/api/v1/auth_token.json).
- **Beeminder Username**: Your Beeminder account username.

## Setup

### Environment Variables

The server requires your Beeminder credentials to be set as environment variables (or system properties):

```bash
export BEEMINDER_API_KEY="your_api_token_here"
export BEEMINDER_USERNAME="your_username_here"
```

### Build

To build the project and create a shadow JAR (all-in-one executable):

```bash
./gradlew build
```

The resulting JAR will be located at `build/libs/mcp-kotlin-template-1.0-SNAPSHOT.jar`.

## Usage

The server supports two transport modes: **stdio** (default, used by most MCP clients like Claude Desktop) and **SSE** (Server-Sent Events).

### Running with Stdio

This is the standard way to connect the server to an MCP-compatible client.

```bash
java -jar build/libs/mcp-kotlin-template-1.0-SNAPSHOT.jar --stdio
```

### Running with SSE (Ktor Plugin)

To start the server using SSE on a specific port (default is 3001):

```bash
java -jar build/libs/mcp-kotlin-template-1.0-SNAPSHOT.jar --sse-server-ktor 3001
```

### Configuration for Claude Desktop

Add the following to your `claude_desktop_config.json`:

```json
{
  "mcpServers": {
    "beeminder": {
      "command": "java",
      "args": [
        "-jar",
        "/path/to/mcp-kotlin-template/build/libs/mcp-kotlin-template-1.0-SNAPSHOT.jar",
        "--stdio"
      ],
      "env": {
        "BEEMINDER_API_KEY": "your_api_token_here",
        "BEEMINDER_USERNAME": "your_username_here"
      }
    }
  }
}
```

## Available Tools

- `get_goal`: Returns information about a specific goal.
- `list_goals`: Returns all active goals.
- `get_archived_goals`: Returns all archived goals.
- `create_goal`: Creates a new Beeminder goal.
- `update_goal`: Updates an existing goal.
- `delete_goal`: Deletes a goal.
- `get_datapoints`: Returns datapoints for a specific goal.
- `create_datapoint`: Creates a single datapoint.
- `create_multiple_datapoints`: Creates multiple datapoints at once.
- `delete_datapoint`: Deletes a specific datapoint.
- `get_user`: Returns information about the current user.

## Prompts

- `beeminder_instructions`: Provides the LLM with comprehensive instructions on Beeminder's philosophy, goal types, and best practices.

## Development and Testing

To run tests:

```bash
./gradlew test
```

Tests use `MCPServerTestWrapper` for integration testing of tools and prompts.

## License

This project is licensed under the MIT License.
