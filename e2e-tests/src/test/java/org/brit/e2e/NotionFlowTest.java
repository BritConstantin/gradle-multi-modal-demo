package org.brit.e2e;

import org.brit.api.NotionClient;
import org.brit.core.config.NotionConfig;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class NotionFlowTest {

    private final NotionConfig config = new NotionConfig();
    private final NotionClient notionClient = new NotionClient(config);


    @Test
    void create_simple_child_page_under_parent() {
        String title = "API demo " + System.currentTimeMillis();

        String pageId = notionClient.createChildPageUnderParent(title);

        assertNotNull(pageId);
    }

}
