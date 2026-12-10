package com.stqa.wordpress.tests;

import com.stqa.wordpress.base.BaseTest;
import com.stqa.wordpress.pages.DashboardPage;
import org.testng.Assert;
import org.testng.annotations.Test;

/**
 * TC_WP_02: Navigate to WordPress Administration Dashboard (/wp-admin/)
 * and verify dashboard heading and core admin menu items.
 */
public class TC02_AdminNavigationTest extends BaseTest {

    @Test(description = "TC_WP_02: Navigate to wp-admin Dashboard and verify administration interface")
    public void testNavigateToWpAdminDashboard() {
        logStep("Step 1: Open WordPress Playground frontend");
        shellPage.open(getBaseUrl());

        logStep("Step 2: Click site name link in WordPress toolbar to enter wp-admin");
        DashboardPage dashboard = shellPage.clickAdminSiteLink();

        logStep("Step 3: Verify dock URL path updated to /wp-admin/");
        String dockPath = shellPage.getDockUrlPath();
        logStep("Observed dock URL path: " + dockPath);
        Assert.assertTrue(dockPath.contains("/wp-admin"),
                "Expected dock URL path to contain /wp-admin, found: " + dockPath);

        logStep("Step 4: Verify Dashboard heading is displayed");
        String heading = dashboard.getDashboardHeading();
        Assert.assertEquals(heading, "Dashboard", "Expected Dashboard heading.");

        logStep("Step 5: Verify core administration sidebar menus (Posts, Media, Pages, Appearance, Settings)");
        Assert.assertTrue(dashboard.isAdminMenuDisplayed(),
                "Expected WordPress admin sidebar and core menus to be visible.");

        captureEvidence("TC_WP_02_Admin_Dashboard");
    }
}
