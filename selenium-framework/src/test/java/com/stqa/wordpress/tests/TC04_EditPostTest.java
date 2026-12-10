package com.stqa.wordpress.tests;

import com.stqa.wordpress.base.BaseTest;
import com.stqa.wordpress.pages.DashboardPage;
import com.stqa.wordpress.pages.PostEditorPage;
import com.stqa.wordpress.pages.PostsPage;
import org.testng.Assert;
import org.testng.annotations.Test;

/**
 * TC_WP_04: Edit an existing post ("Hello world!") in All Posts,
 * update its title and content, save changes, and verify persistence.
 */
public class TC04_EditPostTest extends BaseTest {

    @Test(description = "TC_WP_04: Edit existing post 'Hello world!' and verify updated content")
    public void testEditExistingPost() {
        String existingTitle = "Hello world!";
        String updatedTitle = "Hello world! Updated via STQA";
        String updatedContent = "Updated body content verified by Selenium WebDriver.";

        logStep("Step 1: Boot WordPress Playground directly into wp-admin");
        shellPage.open(getAdminUrl());
        DashboardPage dashboard = new DashboardPage(driver);

        logStep("Step 2: Open Posts -> All Posts and locate '" + existingTitle + "'");
        PostsPage postsPage = dashboard.openAllPosts();
        Assert.assertEquals(postsPage.getPageHeading(), "Posts");
        Assert.assertTrue(postsPage.isPostListed(existingTitle), "Default post 'Hello world!' should exist.");

        logStep("Step 3: Open '" + existingTitle + "' in Gutenberg editor");
        PostEditorPage editor = postsPage.openPostByTitle(existingTitle);
        editor.waitForEditorLoaded();

        logStep("Step 4: Modify post title and body content");
        editor.setPostTitle(updatedTitle);
        editor.setPostContent(updatedContent);

        logStep("Step 5: Click Save/Update and verify 'Post updated.' snackbar");
        editor.updatePost();
        String snackbar = editor.getSnackbarMessage();
        logStep("Observed snackbar notice: " + snackbar);
        Assert.assertTrue(snackbar.toLowerCase().contains("updated"),
                "Expected update confirmation snackbar, found: " + snackbar);

        logStep("Step 6: Return to All Posts and verify updated post title is saved");
        shellPage.navigateToWordPressPath("/wp-admin/edit.php");
        Assert.assertTrue(postsPage.isPostListed(updatedTitle),
                "Updated post title should appear in All Posts table: " + updatedTitle);

        captureEvidence("TC_WP_04_Edit_Post_Verified");
    }
}
