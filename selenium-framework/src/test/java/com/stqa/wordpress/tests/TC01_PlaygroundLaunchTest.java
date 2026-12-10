package com.stqa.wordpress.tests;

import com.stqa.wordpress.base.BaseTest;
import org.testng.Assert;
import org.testng.annotations.Test;

/**
 * TC_WP_01: Launch WordPress Playground and verify WASM sandbox boots cleanly,
 * outer dock tools are displayed, auto-login as admin is active, and site content loads.
 */
public class TC01_PlaygroundLaunchTest extends BaseTest {

    @Test(description = "TC_WP_01: Verify WordPress Playground launches, boots WASM sandbox, and loads frontend site")
    public void testPlaygroundLaunchAndBoot() {
        logStep("Step 1: Open WordPress Playground URL: " + getBaseUrl());
        shellPage.open(getBaseUrl());

        logStep("Step 2: Verify outer Playground dock navigation bar is visible");
        Assert.assertTrue(shellPage.isDockVisible(), "Playground tools dock should be visible.");

        logStep("Step 3: Verify WordPress sandbox iframe source uses scoped wpsandbox origin");
        String iframeSrc = shellPage.getSandboxIframeSrc();
        logStep("Observed sandbox iframe src: " + iframeSrc);
        Assert.assertTrue(iframeSrc.contains("wpsandbox.wordpress.net/scope:"),
                "Expected scoped wpsandbox iframe URL, found: " + iframeSrc);

        logStep("Step 4: Verify auto-login session as 'admin' in WordPress admin bar");
        String greeting = shellPage.getAdminBarUserGreeting();
        logStep("Observed admin bar greeting: " + greeting);
        Assert.assertTrue(greeting.toLowerCase().contains("admin"),
                "Expected auto-login greeting to contain 'admin', found: " + greeting);

        logStep("Step 5: Verify site title/content renders on frontend");
        String siteTitle = shellPage.getFrontendContentSummary();
        Assert.assertFalse(siteTitle.isBlank(), "Frontend site title should not be blank.");

        captureEvidence("TC_WP_01_Playground_Launch");
    }
}
