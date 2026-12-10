package com.stqa.wordpress.pages;

import com.stqa.wordpress.config.ConfigReader;
import com.stqa.wordpress.utils.WaitUtils;
import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

/**
 * Page Object for the Gutenberg Block Editor (/wp-admin/post-new.php and post.php).
 * Handles the 3rd-level nested iframe[name='editor-canvas'] for post title and blocks.
 */
public class PostEditorPage extends BasePage {

    private static final By WELCOME_MODAL_CLOSE = By.cssSelector("div[role='dialog'] button[aria-label='Close']");
    private static final By EDITOR_CANVAS_FRAME = By.cssSelector("iframe[name='editor-canvas']");
    private static final By TITLE_INPUT = By.cssSelector("[aria-label='Add title'][contenteditable='true']");
    private static final By DEFAULT_BLOCK_APPENDER = By.cssSelector("[aria-label='Add default block']");
    private static final By FIRST_PARAGRAPH_BLOCK = By.cssSelector("p.wp-block-paragraph");
    private static final By PUBLISH_PANEL_TOGGLE = By.cssSelector("button.editor-post-publish-panel__toggle");
    private static final By PRE_PUBLISH_CONFIRM = By.cssSelector("div.editor-post-publish-panel button.editor-post-publish-button");
    private static final By SAVE_UPDATE_BUTTON = By.cssSelector("button.editor-post-publish-button__button");
    private static final By POST_PUBLISHED_HEADER = By.cssSelector(".post-publish-panel__postpublish-header");
    private static final By SNACKBAR_NOTICE = By.cssSelector(".components-snackbar__content");
    private static final By VIEW_POST_LINK = By.cssSelector(".post-publish-panel__postpublish-buttons a");

    public PostEditorPage(WebDriver driver) {
        super(driver);
    }

    public void waitForEditorLoaded() {
        switchToWordPressFrame();
        int timeout = ConfigReader.getInt("explicit.wait.seconds");
        dismissWelcomeGuideIfPresent();
        WaitUtils.waitForPresence(driver, EDITOR_CANVAS_FRAME);
        WaitUtils.waitForFrameAndSwitch(driver, EDITOR_CANVAS_FRAME, timeout);
        waitForVisible(TITLE_INPUT);
        driver.switchTo().parentFrame();
        log.info("Gutenberg Block Editor loaded successfully.");
    }

    public void dismissWelcomeGuideIfPresent() {
        switchToWordPressFrame();
        if (WaitUtils.isElementPresent(driver, WELCOME_MODAL_CLOSE, 5)) {
            log.info("Dismissing Gutenberg Welcome Guide modal.");
            click(WELCOME_MODAL_CLOSE);
        }
    }

    public void setPostTitle(String title) {
        switchToWordPressFrame();
        WaitUtils.waitForFrameAndSwitch(driver, EDITOR_CANVAS_FRAME, ConfigReader.getInt("explicit.wait.seconds"));
        clearAndType(TITLE_INPUT, title);
        driver.switchTo().parentFrame();
        log.info("Entered post title: {}", title);
    }

    public void setPostContent(String content) {
        switchToWordPressFrame();
        WaitUtils.waitForFrameAndSwitch(driver, EDITOR_CANVAS_FRAME, ConfigReader.getInt("explicit.wait.seconds"));

        if (WaitUtils.isElementPresent(driver, DEFAULT_BLOCK_APPENDER, 4)) {
            click(DEFAULT_BLOCK_APPENDER);
            driver.switchTo().activeElement().sendKeys(content);
        } else if (WaitUtils.isElementPresent(driver, FIRST_PARAGRAPH_BLOCK, 4)) {
            WebElement p = waitForVisible(FIRST_PARAGRAPH_BLOCK);
            p.click();
            Keys modifier = isMac() ? Keys.COMMAND : Keys.CONTROL;
            p.sendKeys(Keys.chord(modifier, "a"));
            p.sendKeys(Keys.BACK_SPACE);
            p.sendKeys(content);
        } else {
            WebElement titleEl = waitForVisible(TITLE_INPUT);
            titleEl.click();
            titleEl.sendKeys(Keys.ENTER);
            driver.switchTo().activeElement().sendKeys(content);
        }

        driver.switchTo().parentFrame();
        log.info("Entered post body content.");
    }

    public void publishNewPost() {
        switchToWordPressFrame();
        log.info("Publishing new post...");
        click(PUBLISH_PANEL_TOGGLE);
        click(PRE_PUBLISH_CONFIRM);
        waitForVisible(POST_PUBLISHED_HEADER);
        log.info("Post published confirmation visible.");
    }

    public void updatePost() {
        switchToWordPressFrame();
        log.info("Updating existing post...");
        click(SAVE_UPDATE_BUTTON);
        waitForVisible(SNACKBAR_NOTICE);
        log.info("Post update snackbar visible: {}", getText(SNACKBAR_NOTICE));
    }

    public String getPublishedHeaderText() {
        switchToWordPressFrame();
        return getText(POST_PUBLISHED_HEADER);
    }

    public String getSnackbarMessage() {
        switchToWordPressFrame();
        return getText(SNACKBAR_NOTICE);
    }

    public boolean isViewPostLinkDisplayed() {
        switchToWordPressFrame();
        return WaitUtils.isElementPresent(driver, VIEW_POST_LINK, 10);
    }
}
