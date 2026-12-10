package com.stqa.wordpress.pages;

import com.stqa.wordpress.config.ConfigReader;
import com.stqa.wordpress.utils.WaitUtils;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import java.util.List;

/**
 * Page Object for WordPress All Posts listing (/wp-admin/edit.php).
 */
public class PostsPage extends BasePage {

    private static final By PAGE_HEADING = By.cssSelector("h1.wp-heading-inline");
    private static final By ADD_POST_BUTTON = By.cssSelector("a.page-title-action");
    private static final By POST_ROW_TITLES = By.cssSelector("#the-list a.row-title");
    private static final By SEARCH_INPUT = By.id("post-search-input");
    private static final By SEARCH_SUBMIT = By.id("search-submit");

    public PostsPage(WebDriver driver) {
        super(driver);
    }

    public String getPageHeading() {
        switchToWordPressFrame();
        return getText(PAGE_HEADING);
    }

    public PostEditorPage clickAddPost() {
        switchToWordPressFrame();
        log.info("Clicking Add Post button on Posts page.");
        click(ADD_POST_BUTTON);
        WaitUtils.waitForDocumentReady(driver, ConfigReader.getInt("explicit.wait.seconds"));
        return new PostEditorPage(driver);
    }

    public boolean isPostListed(String expectedTitle) {
        switchToWordPressFrame();
        waitForVisible(By.id("the-list"));
        List<WebElement> titles = driver.findElements(POST_ROW_TITLES);
        return titles.stream().anyMatch(el -> expectedTitle.equals(el.getText().trim()));
    }

    public PostEditorPage openPostByTitle(String title) {
        switchToWordPressFrame();
        waitForVisible(By.id("the-list"));
        List<WebElement> titles = driver.findElements(POST_ROW_TITLES);
        for (WebElement el : titles) {
            if (title.equals(el.getText().trim())) {
                log.info("Opening post '{}' for editing.", title);
                scrollIntoView(el);
                el.click();
                WaitUtils.waitForDocumentReady(driver, ConfigReader.getInt("explicit.wait.seconds"));
                return new PostEditorPage(driver);
            }
        }
        throw new IllegalStateException("Post not found in All Posts table: " + title);
    }

    public void searchPost(String query) {
        switchToWordPressFrame();
        clearAndType(SEARCH_INPUT, query);
        click(SEARCH_SUBMIT);
        WaitUtils.waitForDocumentReady(driver, ConfigReader.getInt("explicit.wait.seconds"));
    }
}
