package com.revature.systemTests.pom;

import org.openqa.selenium.*;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.net.URISyntaxException;
import java.net.URL;
import java.nio.file.Paths;
import java.time.Duration;
import java.util.List;
import java.util.Objects;

public class Home {
    // Initializing objects
    private final WebDriver driver;
    private Select select = null; // Used for selection a value in the dropdown
    private String dropdownStatus; // Used to keep track of the value of the dropdown
    private boolean alertStatus; // Used to keep track if submission was successful
    private String mainWindowHandle;
    private String sideWindowHandle;

    // Fetching preloaded elements
    @FindBy(id = "logoutButton") private WebElement logoutButton;
    @FindBy(id = "locationSelect") private WebElement locationSelect;
    @FindBy(id = "deleteInput") private WebElement deleteInput;
    @FindBy(id = "deleteButton") private WebElement deleteButton;
    @FindBy(css = "#inputContainer button.submit-button") private WebElement submitButton;
    @FindBy(id = "celestialTable") private WebElement table;

    private WebElement createNameButton; // Input for the name of moon/planet
    private WebElement planetIdInput; // Input to set the planetID for the moon
    private WebElement imageFileInput; // Input for the image file

    // Constructor to initialize driver
    public Home(WebDriver driver) {
        this.driver = driver;
        PageFactory.initElements(driver, this);
    }

    public void waitForPageToLoad() {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(5));
        wait.until(ExpectedConditions.titleContains("Home"));
    }

    /**
     * Method to click the logout button
     */
    public void logout() { logoutButton.click(); }

    /**
     * Selecting an option from the dropdown
     * @param value the value to select: either "planet" or "moon"
     */
    public void selectOption(String value) {
        if (select == null) { // If the select was not yet initialized
            select = new Select(locationSelect);
        }
        select.selectByValue(value);
        dropdownStatus = value;
    }

    /**
     * Entering text into the deleteInput field
     * The field has the placeholder: name for celestial body to be deleted
     * @param name the name of the planet or moon to delete
     */
    public void enterCelestialBodyToDelete(String name) {
        deleteInput.sendKeys(name);
    }

    /**
     * Clicking the delete button
     */
    public void deleteCelestialBody() {
        deleteButton.click();
        try {
            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(1));
            Alert alert = wait.until(ExpectedConditions.alertIsPresent());
            alert.accept();
            alertStatus = true; // Alert appeared
        } catch (TimeoutException e) {
            alertStatus = false; // No alert appeared
        }
    }

    /**
     * Method to enter the info for moon creation
     * @param name the name of the moon
     * @param planetId the ID of the planet the moon is associated with
     * @param image the RELATIVE path to the image file to use. Relative to test resources directory
     */
    public void enterMoonInfo(String name, String planetId, String image) throws URISyntaxException {
        URL resource = getClass().getResource(image);
        String imagePath = Paths.get(Objects.requireNonNull(resource).toURI()).toString();

        createNameButton = driver.findElement(By.id("moonNameInput"));
        planetIdInput = driver.findElement(By.id("orbitedPlanetInput"));
        imageFileInput = driver.findElement(By.id("moonImageInput"));
        createNameButton.sendKeys(name);
        planetIdInput.sendKeys(planetId);
        imageFileInput.sendKeys(imagePath);
    }

    /**
     * Method to enter the info for moon creation
     * @param name the name of the moon
     * @param planetId the ID of the planet the moon is associated with
     */
    public void enterMoonInfo(String name, String planetId) {
        createNameButton = driver.findElement(By.id("moonNameInput"));
        planetIdInput = driver.findElement(By.id("orbitedPlanetInput"));
        createNameButton.sendKeys(name);
        planetIdInput.sendKeys(planetId);
    }

    /**
     * Method to enter the info for planet creation
     * @param name the name of the planet
     * @param image the RELATIVE path to the image file to use. Relative to test resources directory
     */
    public void enterPlanetInfo(String name, String image) throws URISyntaxException {
        URL resource = getClass().getResource(image);
        String imagePath = Paths.get(Objects.requireNonNull(resource).toURI()).toString();

        createNameButton = driver.findElement(By.id("planetNameInput"));
        imageFileInput = driver.findElement(By.id("planetImageInput"));
        createNameButton.sendKeys(name);
        imageFileInput.sendKeys(imagePath);
    }

    /**
     * Method to enter the info for planet creation
     * @param name the name of the planet
     */
    public void enterPlanetInfo(String name) {
        createNameButton = driver.findElement(By.id("planetNameInput"));
        createNameButton.sendKeys(name);
    }

    /**
     * Method to get the status of a form submission
     * @return true if an alert has appeared; false otherwise
     */
    public boolean getAlertStatus() {
        return alertStatus;
    }

    /**
     * Method to submit the form for planet/moon creation
     */
    public void submitForm() {
        submitButton.click();
        try {
            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(1));
            Alert alert = wait.until(ExpectedConditions.alertIsPresent());
            alert.accept();
            alertStatus = true; // Alert appeared
        } catch (TimeoutException e) {
            alertStatus = false; // No alert appeared
        }
    }

    /**
     *  Method to check if a celestial body exists in the table
     * @param name the name of the celestial body to look for
     * @return true if found the body is found; false otherwise.
     */
    public boolean doesCelestialBodyExist(String name) {
        List<WebElement> bodyNames = table.findElements(By.cssSelector("tr td:nth-child(3)"));
        if (bodyNames.isEmpty()) {
            return false; // Empty list means no planets were found
        }
        for (WebElement bodyName : bodyNames) {
            if (bodyName.getText().equals(name)) {
                return true; // Names match so the planet was found
            }
        }
        return false; // After all loops, no matches so planet was not found
    }

    /**
     * Method to check if the existing planets have the correct owner
     * @param id the ID of the user to compare against
     * @return true if all bodies present have the correct owner; false if
     * at least one does not
     */
    public boolean checkCelestialBodyOwner(String id) {
        List<WebElement> bodyOwners = table.findElements(By.cssSelector("tr td:nth-child(4)"));
        if (bodyOwners.isEmpty()) {
            return true; // Empty list means no planets found
        }
        for (WebElement bodyOwner : bodyOwners) {
            if (!bodyOwner.getText().equals(id)) {
                return false; // ID does not match, so ownership is incorrect
            }
        }
        return true; // All IDs matched so ownership is all correct
    }

    public String getIDofPlanet(String name) {
        List<WebElement> rows = table.findElements(By.xpath("//tr[position() > 1]"));
        for (WebElement row : rows) {
            WebElement nameField = row.findElement(By.cssSelector("td:nth-child(3)"));
            if (!nameField.getText().equals(name)) {
                WebElement prevElement = row.findElement(
                        By.cssSelector("td:nth-child(3)")
                );
                return prevElement.getText();
            }
        }
        return "-1";
    }

    /**
     * Method to check if password appears in plain text
     * @return Returns true if password was found in DOM; false otherwise
     */
    public boolean isPlainTextPasswordInDOM(String password) {
        String xpath = "//*[contains(text(), '" + password + "')]";
        List<WebElement> check = driver.findElements(By.xpath(xpath));
        return !check.isEmpty();
    }

    /**
     * Method to refresh the page
     */
    public void refreshPage() {
        driver.navigate().refresh();
        waitForPageToLoad();
    }

    /**
     * Method to open the planetarium home page in a new tab
     */
    public void openNewHomepageTab() {
        mainWindowHandle = driver.getWindowHandle();
        driver.switchTo().newWindow(WindowType.TAB);
        driver.get("http://localhost:8080/planetarium");
        sideWindowHandle = driver.getWindowHandle();
        waitForPageToLoad();
    }

    /**
     * Method to check if the home page is displayed
     * @return true if the homepage is displayed; false otherwise
     */
    public boolean isHomepageDisplayed() {
        String title = driver.getTitle();
        assert title != null;
        return title.equals("Home");
    }

    /**
     * Method to check if the dynamic content of homepage is displayed
     * @param username The username to check for
     * @return true if the dynamic content is found, false otherwise
     */
    public boolean isPersonalContentDisplayed(String username) {
        String xpath = "//*[contains(text(), " + username + ")]";
        List<WebElement> check = driver.findElements(By.xpath(xpath));
        return !check.isEmpty();
    }

    public void closeTabAndReturn() {
        if (sideWindowHandle != null) {
            driver.close();
            driver.switchTo().window(mainWindowHandle);
            sideWindowHandle = null;
        }
    }
}

