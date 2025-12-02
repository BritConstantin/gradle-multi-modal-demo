package org.brit.api;

import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import org.brit.core.config.NotionConfig;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static io.restassured.RestAssured.given;

public class NotionClient {

    private final NotionConfig config;

    public NotionClient(NotionConfig config) {
        this.config = config;
    }
    public String createWorkspacePage(String title) {
        String body = """
            {
              "parent": {
                "type": "workspace",
                "workspace": trueб
                page_id
              },
              "properties": {
                "title": [
                  {
                    "type": "text",
                    "text": { "content": "%s" }
                  }
                ]
              }
            }
            """.formatted(escapeJson(title));

        var response = baseRequest()
                .body(body)
                .post("/v1/pages")
                .then()
                .extract()
                .response();

        System.out.println("=== [Notion] POST /v1/pages (workspace parent) ===");
        System.out.println("Status: " + response.statusCode());
        System.out.println("Body:");
        System.out.println(response.asPrettyString());

        if (response.statusCode() != 200) {
            throw new IllegalStateException("Failed to create workspace page, status: " + response.statusCode());
        }

        return response.path("id");
    }

    private RequestSpecification baseRequest() {
        return given()
                .baseUri(config.getBaseUrl())
                .header("Authorization", "Bearer " + config.getApiToken())
                .header("Notion-Version", config.getNotionVersion())
                .contentType("application/json");
    }

    public String createChildPageUnderParent(String title) {
        String body = """
            {
              "parent": {
                "page_id": "%s"
              },
              "properties": {
                "title": {
                  "title": [
                    {
                      "text": { "content": "%s" }
                    }
                  ]
                }
              }
            }
            """.formatted(config.getParentPageId(), escapeJson(title));

        var response = baseRequest()
                .body(body)
                .post("/v1/pages")
                .then()
                .extract()
                .response();

        System.out.println("=== [Notion] POST /v1/pages (parent.page_id) ===");
        System.out.println("Status: " + response.statusCode());
        System.out.println("Body:");
        System.out.println(response.asPrettyString());

        if (response.statusCode() != 200) {
            throw new IllegalStateException(
                    "Failed to create child page. Status: " + response.statusCode()
            );
        }

        return response.path("id");
    }
    public String getPageTitle(String pageId) {
        var response = baseRequest()
                .get("/v1/pages/" + pageId)
                .then()
                .extract()
                .response();

        System.out.println("=== [Notion] GET /v1/pages/{id} ===");
        System.out.println("Status: " + response.statusCode());
        System.out.println("Body:");
        System.out.println(response.asPrettyString());

        if (response.statusCode() != 200) {
            throw new IllegalStateException(
                    "Failed to get page. Status: " + response.statusCode()
            );
        }

        // У сторінок тайтл у properties.title.title[0].plain_text
        return response.path("properties.title.title[0].plain_text");
    }
    public void updatePageTitle(String pageId, String newTitle) {
        String body = """
            {
              "properties": {
                "title": {
                  "title": [
                    {
                      "text": { "content": "%s" }
                    }
                  ]
                }
              }
            }
            """.formatted(escapeJson(newTitle));

        var response = baseRequest()
                .body(body)
                .patch("/v1/pages/" + pageId)
                .then()
                .extract()
                .response();

        System.out.println("=== [Notion] PATCH /v1/pages/{id} (update title) ===");
        System.out.println("Status: " + response.statusCode());
        System.out.println("Body:");
        System.out.println(response.asPrettyString());

        if (response.statusCode() != 200) {
            throw new IllegalStateException(
                    "Failed to update page title. Status: " + response.statusCode()
            );
        }
    }
    public void archivePage(String pageId) {
        String body = """
            {
              "archived": true
            }
            """;

        var response = baseRequest()
                .body(body)
                .patch("/v1/pages/" + pageId)
                .then()
                .extract()
                .response();

        System.out.println("=== [Notion] PATCH /v1/pages/{id} (archive) ===");
        System.out.println("Status: " + response.statusCode());
        System.out.println("Body:");
        System.out.println(response.asPrettyString());

        if (response.statusCode() != 200) {
            throw new IllegalStateException(
                    "Failed to archive page. Status: " + response.statusCode()
            );
        }
    }
    public void listChildrenOfParentPage() {
        var response = baseRequest()
                .get("/v1/blocks/" + config.getParentPageId() + "/children?page_size=20")
                .then()
                .extract()
                .response();

        System.out.println("=== [Notion] GET /v1/blocks/{parent}/children ===");
        System.out.println("Status: " + response.statusCode());
        System.out.println("Body:");
        System.out.println(response.asPrettyString());

        if (response.statusCode() != 200) {
            throw new IllegalStateException(
                    "Failed to list children. Status: " + response.statusCode()
            );
        }
    }
    public boolean isPageArchived(String pageId) {
        var response = baseRequest()
                .get("/v1/pages/" + pageId)
                .then()
                .extract()
                .response();

        System.out.println("=== [Notion] GET /v1/pages/{id} (check archived) ===");
        System.out.println("Status: " + response.statusCode());
        System.out.println("Body:");
        System.out.println(response.asPrettyString());

        if (response.statusCode() != 200) {
            throw new IllegalStateException(
                    "Failed to get page for archived flag. Status: " + response.statusCode()
            );
        }

        Boolean archived = response.path("archived");
        return Boolean.TRUE.equals(archived);
    }
    public void appendParagraphBlock(String pageId, String text) {
        String body = """
            {
              "children": [
                {
                  "object": "block",
                  "type": "paragraph",
                  "paragraph": {
                    "rich_text": [
                      {
                        "type": "text",
                        "text": { "content": "%s" }
                      }
                    ]
                  }
                }
              ]
            }
            """.formatted(escapeJson(text));

        var response = baseRequest()
                .body(body)
                .patch("/v1/blocks/" + pageId + "/children")
                .then()
                .extract()
                .response();

        System.out.println("=== [Notion] PATCH /v1/blocks/{id}/children (append) ===");
        System.out.println("Status: " + response.statusCode());
        System.out.println("Body:");
        System.out.println(response.asPrettyString());

        if (response.statusCode() != 200) {
            throw new IllegalStateException(
                    "Failed to append block. Status: " + response.statusCode()
            );
        }
    }
    public List<String> getParagraphTexts(String pageId) {
        var response = baseRequest()
                .get("/v1/blocks/" + pageId + "/children?page_size=100")
                .then()
                .extract()
                .response();

        System.out.println("=== [Notion] GET /v1/blocks/{id}/children ===");
        System.out.println("Status: " + response.statusCode());
        System.out.println("Body:");
        System.out.println(response.asPrettyString());

        if (response.statusCode() != 200) {
            throw new IllegalStateException(
                    "Failed to fetch children. Status: " + response.statusCode()
            );
        }

        List<Map<String, Object>> results = response.path("results");

        List<String> texts = new ArrayList<>();
        for (Map<String, Object> block : results) {
            String type = (String) block.get("type");
            if ("paragraph".equals(type)) {
                Map paragraph = (Map) block.get("paragraph");
                List<Map> richText = (List<Map>) paragraph.get("rich_text");
                if (!richText.isEmpty()) {
                    Map textObj = (Map) ((Map) richText.get(0).get("text"));
                    texts.add((String) textObj.get("content"));
                }
            }
        }
        return texts;
    }

    private String escapeJson(String value) {
        return value.replace("\"", "\\\"");
    }

    public void listDatabases() {
        String body = """
            {
              "filter": {
                "value": "database",
                "property": "object"
              },
              "page_size": 20
            }
            """;

        var response = baseRequest()
                .body(body)
                .post("/v1/search")
                .then()
                .extract()
                .response();

        System.out.println("=== [Notion] POST /v1/search (databases) ===");
        System.out.println("Status: " + response.statusCode());
        System.out.println("Body:");
        System.out.println(response.asPrettyString());

        if (response.statusCode() != 200) {
            throw new IllegalStateException(
                    "Failed to search databases. Status: " + response.statusCode()
            );
        }
    }

}
