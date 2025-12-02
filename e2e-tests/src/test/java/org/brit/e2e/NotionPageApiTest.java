package org.brit.e2e;

import org.brit.api.NotionClient;
import org.brit.core.config.NotionConfig;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class NotionPageApiTest {

    private final NotionConfig config = new NotionConfig();
    private final NotionClient notionClient = new NotionClient(config);

    @Test
    void create_page_under_parent() {
        String title = "API demo create " + System.currentTimeMillis();

        String pageId = notionClient.createChildPageUnderParent(title);

        assertNotNull(pageId, "Page id should not be null");

        String actualTitle = notionClient.getPageTitle(pageId);
        assertEquals(title, actualTitle, "Created page should have expected title");
    }

    @Test
    void update_page_title() {
        String originalTitle = "API demo original " + System.currentTimeMillis();
        String updatedTitle = "API demo updated " + System.currentTimeMillis();

        String pageId = notionClient.createChildPageUnderParent(originalTitle);
        assertNotNull(pageId);

        notionClient.updatePageTitle(pageId, updatedTitle);

        String actualTitle = notionClient.getPageTitle(pageId);
        assertEquals(updatedTitle, actualTitle, "Page title should be updated");
    }

    @Test
    void archive_page() {
        String title = "API demo to archive " + System.currentTimeMillis();

        String pageId = notionClient.createChildPageUnderParent(title);
        assertNotNull(pageId);

        notionClient.archivePage(pageId);

        assertTrue(notionClient.isPageArchived(pageId), "Page should be archived");
    }

    @Test
    void append_paragraph_block_and_verify_it() {
        String title = "API content test " + System.currentTimeMillis();
        String pageId = notionClient.createChildPageUnderParent(title);
        assertNotNull(pageId);

        String message = "Hello from automation! " + System.currentTimeMillis();
        notionClient.appendParagraphBlock(pageId, message);

        List<String> paragraphs = notionClient.getParagraphTexts(pageId);

        assertTrue(
                paragraphs.contains(message),
                "Paragraph block should contain the appended text"
        );
    }

}
