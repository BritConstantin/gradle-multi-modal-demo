package org.brit.e2e;

import org.brit.core.config.NotionConfig;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class EnvTest {

    @Test
    void can_read_envTest() {
        NotionConfig c = new NotionConfig();

        assertNotNull(c.getApiToken());
//        assertNotNull(c.getDatabaseId());
        assertNotNull(c.getBaseUrl());
        assertNotNull(c.getNotionVersion());
        assertNotNull(c.getNotionVersion());

        System.out.println("NOTION_API_TOKEN = " + c.getApiToken().substring(0, 8) + "...");
//        System.out.println("NOTION_DATABASE_ID = " + c.getDatabaseId());
//        System.out.println("NOTION_DATA_SOURCE_ID = " + c.getDataSourceId());
        System.out.println("NOTION_BASE_URL = " + c.getBaseUrl());
        System.out.println("NOTION_VERSION = " + c.getNotionVersion());
    }
}
