package com.stqa.wordpress.tests;

import com.stqa.wordpress.base.BaseTest;
import com.stqa.wordpress.pages.DashboardPage;
import com.stqa.wordpress.pages.PostEditorPage;
import com.stqa.wordpress.pages.PostsPage;
import org.testng.Assert;
import org.testng.annotations.Test;

/**
 * TC_WP_03: Create and publish a new WordPress post using the Gutenberg Block Editor
 * and verify it appears in All Posts.
 */
public class TC03_CreatePostTest extends BaseTest {

    @Test(description = "TC_WP_03: Create a new post in Gutenberg editor, publish it, and verify creation")
    public void testCreateAndPublishNewPost() {
        String postTitle = "STQA Automated Post " + System.currentTimeMillis();
        String postBody = "This post was created and published automatically using Selenium WebDriver POM.";

        logStep("Step 1: Boot WordPress Playground directly into wp-admin");
        shellPage.open(getAdminUrl());
        DashboardPage dashboard = new DashboardPage(driver);

        logStep("Step 2: Navigate to Posts -> Add Post");
        PostEditorPage editor = dashboard.openAddNewPost();
        editor.waitForEditorLoaded();

        logStep("Step 3: Enter post title and paragraph content inside editor-canvas iframe");
        editor.setPostTitle(postTitle);
        editor.setPostContent(postBody);

        logStep("Step 4: Publish the new post and verify published confirmation");
        editor.publishNewPost();
        String publishHeader = editor.getPublishedHeaderText();
        logStep("Publish confirmation header: " + publishHeader);
        Assert.assertTrue(publishHeader.contains("is now live") || editor.isViewPostLinkDisplayed(),
                "Expected post publish confirmation.");
        captureEvidence("TC_WP_03_Post_Published");

        logStep("Step 5: Navigate to All Posts (/wp-admin/edit.php) and verify post is listed");
        shellPage.navigateToWordPressPath("/wp-admin/edit.php");
        PostsPage postsPage = new PostsPage(driver);
        Assert.assertTrue(postsPage.isPostListed(postTitle),
                "Newly created post should appear in All Posts table: " + postTitle);

        captureEvidence("TC_WP_03_All_Posts_Verified");
    }
}
