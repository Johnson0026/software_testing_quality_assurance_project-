package com.stqa.wordpress.pages;

import com.stqa.wordpress.config.ConfigReader;
import com.stqa.wordpress.utils.WaitUtils;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/**
 * Page Object for the WordPress Administration Dashboard (/wp-admin/).
 */
public class DashboardPage extends BasePage {

    private static final By DASHBOARD_HEADING = By.cssSelector("div.wrap h1");
    private static final By ADMIN_MENU = By.id("adminmenu");
    private static final By MENU_POSTS = By.cssSelector("#menu-posts > a");
    private static final By MENU_MEDIA = By.cssSelector("#menu-media > a");
    private static final By MENU_PAGES = By.cssSelector("#menu-pages > a");
    private static final By MENU_APPEARANCE = By.cssSelector("#menu-appearance > a");
    private static final By MENU_SETTINGS = By.cssSelector("#menu-settings > a");
    private static final By SUBMENU_ALL_POSTS = By.cssSelector("#menu-posts a[href='edit.php']");
    private static final By SUBMENU_ADD_POST = By.cssSelector("#menu-posts a[href='post-new.php']");
    private static final By SUBMENU_CATEGORIES = By.cssSelector("#menu-posts a[href='edit-tags.php?taxonomy=category']");
    private static final By SUBMENU_GENERAL_SETTINGS = By.cssSelector("#menu-settings a[href='options-general.php']");

    public DashboardPage(WebDriver driver) {
        super(driver);
    }

    public String getDashboardHeading() {
        switchToWordPressFrame();
        return getText(DASHBOARD_HEADING);
    }

    public boolean isAdminMenuDisplayed() {
        switchToWordPressFrame();
        return WaitUtils.isElementPresent(driver, ADMIN_MENU, 10)
                && WaitUtils.isElementPresent(driver, MENU_POSTS, 5)
                && WaitUtils.isElementPresent(driver, MENU_MEDIA, 5)
                && WaitUtils.isElementPresent(driver, MENU_PAGES, 5)
                && WaitUtils.isElementPresent(driver, MENU_APPEARANCE, 5)
                && WaitUtils.isElementPresent(driver, MENU_SETTINGS, 5);
    }

    public PostsPage openAllPosts() {
        switchToWordPressFrame();
        log.info("Opening Posts -> All Posts");
        click(MENU_POSTS);
        if (WaitUtils.isElementPresent(driver, SUBMENU_ALL_POSTS, 5)) {
            click(SUBMENU_ALL_POSTS);
        }
        WaitUtils.waitForDocumentReady(driver, ConfigReader.getInt("explicit.wait.seconds"));
        return new PostsPage(driver);
    }

    public PostEditorPage openAddNewPost() {
        switchToWordPressFrame();
        log.info("Opening Posts -> Add Post");
        click(MENU_POSTS);
        click(SUBMENU_ADD_POST);
        WaitUtils.waitForDocumentReady(driver, ConfigReader.getInt("explicit.wait.seconds"));
        return new PostEditorPage(driver);
    }

    public CategoriesPage openCategories() {
        switchToWordPressFrame();
        log.info("Opening Posts -> Categories");
        click(MENU_POSTS);
        click(SUBMENU_CATEGORIES);
        WaitUtils.waitForDocumentReady(driver, ConfigReader.getInt("explicit.wait.seconds"));
        return new CategoriesPage(driver);
    }

    public GeneralSettingsPage openGeneralSettings() {
        switchToWordPressFrame();
        log.info("Opening Settings -> General");
        click(MENU_SETTINGS);
        if (WaitUtils.isElementPresent(driver, SUBMENU_GENERAL_SETTINGS, 5)) {
            click(SUBMENU_GENERAL_SETTINGS);
        }
        WaitUtils.waitForDocumentReady(driver, ConfigReader.getInt("explicit.wait.seconds"));
        return new GeneralSettingsPage(driver);
    }
}
