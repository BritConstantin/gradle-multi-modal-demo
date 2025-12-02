package org.brit.core.config;

import io.github.cdimascio.dotenv.Dotenv;

public class NotionConfig {

    private static final Dotenv dotenv = Dotenv.configure()
            .directory("../")
            .filename(".env")
            .ignoreIfMalformed()
            .ignoreIfMissing()
            .load();

    public String getApiToken() {
        return require("NOTION_API_TOKEN");
    }

    public String getParentPageId() {
        return require("NOTION_PARENT_PAGE_ID");
    }

    public String getBaseUrl() {
        return getenvOrDefault("NOTION_BASE_URL", "https://api.notion.com");
    }

    public String getNotionVersion() {
        return getenvOrDefault("NOTION_VERSION", "2025-09-03");
    }

    private String require(String name) {
        String value = dotenv.get(name);
        if (value == null || value.isBlank()) {
            throw new IllegalStateException("Missing required env variable: " + name);
        }
        return value;
    }

    private String getenvOrDefault(String name, String defaultValue) {
        String value = dotenv.get(name);
        return (value == null || value.isBlank()) ? defaultValue : value;
    }
}
