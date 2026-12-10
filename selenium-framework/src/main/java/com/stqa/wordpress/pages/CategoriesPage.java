package com.stqa.wordpress.pages;

import com.stqa.wordpress.config.ConfigReader;
import com.stqa.wordpress.utils.WaitUtils;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import java.util.List;

/**
 * Page Object for WordPress Categories management (/wp-admin/edit-tags.php?taxonomy=category).
 */
public class CategoriesPage extends BasePage {

    private static final By PAGE_HEADING = By.cssSelector("div.wrap h1");
    private static final By NAME_INPUT = By.id("tag-name");
    private static final By SLUG_INPUT = By.id("tag-slug");
    private static final By DESCRIPTION_INPUT = By.id("tag-description");
    private static final By ADD_CATEGORY_BUTTON = By.id("submit");
    private static final By CATEGORY_ROWS = By.cssSelector("#the-list tr");
    private static final By CATEGORY_ROW_TITLES = By.cssSelector("#the-list a.row-title");

    public CategoriesPage(WebDriver driver) {
        super(driver);
    }

    public String getPageHeading() {
        switchToWordPressFrame();
        return getText(PAGE_HEADING);
    }

    public void createCategory(String name, String slug, String description) {
        switchToWordPressFrame();
        log.info("Creating category [name={}, slug={}]", name, slug);
        clearAndType(NAME_INPUT, name);
        clearAndType(SLUG_INPUT, slug);
        clearAndType(DESCRIPTION_INPUT, description);
        click(ADD_CATEGORY_BUTTON);

        WaitUtils.getWait(driver, ConfigReader.getInt("explicit.wait.seconds")).until(d ->
                d.findElements(CATEGORY_ROW_TITLES).stream()
                        .anyMatch(el -> name.equals(el.getText().trim()))
        );
        log.info("Category '{}' appeared in Categories table.", name);
    }

    public boolean isCategoryPresent(String name) {
        switchToWordPressFrame();
        waitForVisible(By.id("the-list"));
        List<WebElement> titles = driver.findElements(CATEGORY_ROW_TITLES);
        return titles.stream().anyMatch(el -> name.equals(el.getText().trim()));
    }

    public String getCategoryRowText(String name) {
        switchToWordPressFrame();
        List<WebElement> rows = driver.findElements(CATEGORY_ROWS);
        for (WebElement row : rows) {
            if (row.getText().contains(name)) {
                return row.getText();
            }
        }
        return "";
    }
}
