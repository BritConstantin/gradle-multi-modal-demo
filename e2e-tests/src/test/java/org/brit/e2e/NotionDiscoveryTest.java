package org.brit.e2e;

import org.brit.api.NotionClient;
import org.brit.core.config.NotionConfig;
import org.junit.jupiter.api.Test;

class NotionDiscoveryTest {

    private final NotionConfig config = new NotionConfig();
    private final NotionClient notionClient = new NotionClient(config);

    @Test
    void list_all_accessible_databases() {
        notionClient.listDatabases();
    }
}
