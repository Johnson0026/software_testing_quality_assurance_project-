package com.stqa.wordpress.tests;

import com.stqa.wordpress.base.BaseTest;
import com.stqa.wordpress.pages.CategoriesPage;
import com.stqa.wordpress.pages.DashboardPage;
import org.testng.Assert;
import org.testng.annotations.Test;

/**
 * TC_WP_05: Manage post categories in WordPress Playground.
 * Note: Twenty Twenty-Five is a block theme, so classic Appearance -> Menus is absent;
 * category taxonomy management is used for navigation/taxonomy verification.
 */
public class TC05_ManageCategoriesTest extends BaseTest {

    @Test(description = "TC_WP_05: Create and verify a new post category in Posts -> Categories")
    public void testCreateAndVerifyCategory() {
        String catName = "STQA Automation";
        String catSlug = "stqa-automation";
        String catDesc = "Automated category created during STQA testing.";

        logStep("Step 1: Boot WordPress Playground directly into wp-admin");
        shellPage.open(getAdminUrl());
        DashboardPage dashboard = new DashboardPage(driver);

        logStep("Step 2: Navigate to Posts -> Categories");
        CategoriesPage categoriesPage = dashboard.openCategories();
        Assert.assertEquals(categoriesPage.getPageHeading(), "Categories");
        Assert.assertTrue(categoriesPage.isCategoryPresent("Uncategorized"),
                "Default 'Uncategorized' category should be listed.");

        logStep("Step 3: Create new category '" + catName + "' with slug '" + catSlug + "'");
        categoriesPage.createCategory(catName, catSlug, catDesc);

        logStep("Step 4: Verify new category appears in Categories table with expected slug and description");
        Assert.assertTrue(categoriesPage.isCategoryPresent(catName),
                "Newly created category should be visible in Categories table.");
        String rowText = categoriesPage.getCategoryRowText(catName);
        logStep("Observed category row text: " + rowText);
        Assert.assertTrue(rowText.contains(catSlug), "Category row should contain slug: " + catSlug);

        captureEvidence("TC_WP_05_Categories_Verified");
    }
}
