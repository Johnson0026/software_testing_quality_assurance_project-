package com.stqa.wordpress.pages;

import com.stqa.wordpress.config.ConfigReader;
import com.stqa.wordpress.utils.WaitUtils;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/**
 * Page Object for WordPress General Settings (/wp-admin/options-general.php).
 */
public class GeneralSettingsPage extends BasePage {

    private static final By PAGE_HEADING = By.cssSelector("div.wrap h1");
    private static final By SITE_TITLE_INPUT = By.id("blogname");
    private static final By TAGLINE_INPUT = By.id("blogdescription");
    private static final By WORDPRESS_ADDRESS_INPUT = By.id("siteurl");
    private static final By SITE_ADDRESS_INPUT = By.id("home");
    private static final By ADMIN_EMAIL_INPUT = By.id("new_admin_email");
    private static final By SAVE_CHANGES_BUTTON = By.id("submit");
    private static final By SETTINGS_SAVED_NOTICE = By.cssSelector("#setting-error-settings_updated, div.notice-success");
    private static final By ADMIN_BAR_SITE_NAME = By.cssSelector("#wp-admin-bar-site-name > a");

    public GeneralSettingsPage(WebDriver driver) {
        super(driver);
    }

    public String getPageHeading() {
        switchToWordPressFrame();
        return getText(PAGE_HEADING);
    }

    public String getSiteTitle() {
        switchToWordPressFrame();
        return getValue(SITE_TITLE_INPUT);
    }

    public String getTagline() {
        switchToWordPressFrame();
        return getValue(TAGLINE_INPUT);
    }

    public String getAdminEmail() {
        switchToWordPressFrame();
        return getValue(ADMIN_EMAIL_INPUT);
    }

    public boolean isWordPressAddressDisabled() {
        switchToWordPressFrame();
        return !waitForVisible(WORDPRESS_ADDRESS_INPUT).isEnabled();
    }

    public boolean isSiteAddressDisabled() {
        switchToWordPressFrame();
        return !waitForVisible(SITE_ADDRESS_INPUT).isEnabled();
    }

    public void updateSiteTitleAndTagline(String newTitle, String newTagline) {
        switchToWordPressFrame();
        log.info("Updating General Settings [Site Title={}, Tagline={}]", newTitle, newTagline);
        clearAndType(SITE_TITLE_INPUT, newTitle);
        clearAndType(TAGLINE_INPUT, newTagline);
        click(SAVE_CHANGES_BUTTON);
        WaitUtils.waitForDocumentReady(driver, ConfigReader.getInt("explicit.wait.seconds"));
        waitForVisible(SETTINGS_SAVED_NOTICE);
    }

    public String getSettingsSavedNotice() {
        switchToWordPressFrame();
        return getText(SETTINGS_SAVED_NOTICE);
    }

    public String getAdminBarSiteTitle() {
        switchToWordPressFrame();
        return getText(ADMIN_BAR_SITE_NAME);
    }
}
