package org.beingtech.cowork.config;

public enum McpTransportType {

    STDIO,

    STREAMABLE_HTTP;

    public static McpTransportType from(String value) {

        if (value == null) {
            return STDIO;
        }

        return switch (value.trim().toLowerCase()) {

            case "stdio" -> STDIO;

            case "streamable-http", "streamable_http" -> STREAMABLE_HTTP;

            default -> throw new IllegalArgumentException(
                    "Unsupported MCP transport : " + value);
        };
    }
}

