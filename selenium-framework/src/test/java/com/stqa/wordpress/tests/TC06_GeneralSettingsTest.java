package com.stqa.wordpress.tests;

import com.stqa.wordpress.base.BaseTest;
import com.stqa.wordpress.pages.DashboardPage;
import com.stqa.wordpress.pages.GeneralSettingsPage;
import org.testng.Assert;
import org.testng.annotations.Test;

/**
 * TC_WP_06: Verify General Settings availability, sandbox URL restrictions,
 * and Site Title / Tagline persistence in WordPress Playground.
 */
public class TC06_GeneralSettingsTest extends BaseTest {

    @Test(description = "TC_WP_06: Verify General Settings, sandbox URL locks, and update Site Title/Tagline")
    public void testGeneralSettingsUpdateAndSandboxConstraints() {
        String newSiteTitle = "STQA CMS Demo Site";
        String newTagline = "Automated Quality Assurance Testing";

        logStep("Step 1: Boot WordPress Playground directly into wp-admin");
        shellPage.open(getAdminUrl());
        DashboardPage dashboard = new DashboardPage(driver);

        logStep("Step 2: Navigate to Settings -> General");
        GeneralSettingsPage settingsPage = dashboard.openGeneralSettings();
        Assert.assertEquals(settingsPage.getPageHeading(), "General Settings");

        logStep("Step 3: Verify Playground sandbox locks WordPress Address and Site Address fields");
        Assert.assertTrue(settingsPage.isWordPressAddressDisabled(),
                "WordPress Address (URL) should be disabled in Playground sandbox.");
        Assert.assertTrue(settingsPage.isSiteAddressDisabled(),
                "Site Address (URL) should be disabled in Playground sandbox.");
        Assert.assertEquals(settingsPage.getAdminEmail(), "admin@localhost.com",
                "Expected Playground default admin email.");

        logStep("Step 4: Update Site Title and Tagline and save settings");
        settingsPage.updateSiteTitleAndTagline(newSiteTitle, newTagline);
        String savedNotice = settingsPage.getSettingsSavedNotice();
        logStep("Observed notice: " + savedNotice);
        Assert.assertTrue(savedNotice.contains("Settings saved"),
                "Expected 'Settings saved.' confirmation message.");

        logStep("Step 5: Verify updated Site Title and Tagline persist in form and admin toolbar");
        Assert.assertEquals(settingsPage.getSiteTitle(), newSiteTitle);
        Assert.assertEquals(settingsPage.getTagline(), newTagline);
        Assert.assertEquals(settingsPage.getAdminBarSiteTitle(), newSiteTitle);

        captureEvidence("TC_WP_06_General_Settings_Verified");
    }
}
