package com.revature.systemTests.hooks;

import com.revature.systemTests.pom.PageObjectManager;
import com.revature.utility.ApplicationLifecycle;
import io.cucumber.java.*;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Duration;

/** Starts one visible Chrome session for the suite, as in the main branch. */
public class Hooks {
    public static WebDriver driver;
    public static PageObjectManager pages;
    public static int screenshotCount;
    public static String currentScenario;

    private static void setupDriver() {
        driver = new ChromeDriver();
        driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(20));
        driver.manage().window().maximize();
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(2));

        pages = new PageObjectManager(driver);
    }

    private static void resetDatabase() {
        try {
            HttpClient client = HttpClient.newHttpClient();
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create("http://localhost:8080/reset"))
                    .POST(HttpRequest.BodyPublishers.noBody())
                    .build();

            HttpResponse<String> response = client.send(
                    request,
                    HttpResponse.BodyHandlers.ofString()
            );

            if (response.statusCode() / 100 != 2)  {
                throw new RuntimeException("Database reset failed: " + response.statusCode());
            }
        } catch (IOException e) {
            throw new RuntimeException("Unable to communicate with the application.", e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("Database reset request was interrupted.", e);
        }
    }

    @BeforeAll
    public static void setup() {
        try {
            ApplicationLifecycle.start();
            ApplicationLifecycle.waitUntilReady();
            resetDatabase();
            setupDriver();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private static void quitDriver() {
        try {
            if (driver != null) {
                driver.quit();
            }
        } finally {
            pages = null;
            driver = null;
        }
    }

    @AfterAll
    public static void teardown() {
        quitDriver();
        ApplicationLifecycle.stop();
    }

    @Before
    public static void setScenarioAndCount(Scenario scenario) {
        if (!scenario.getName().equalsIgnoreCase(currentScenario)) {
            screenshotCount = 0;
            currentScenario = scenario.getName();
        }
    }

    @After
    public static void captureScreenshot(Scenario scenario) {
        if (scenario.isFailed()) {
            if (driver instanceof TakesScreenshot screenshotDriver) {
                try {
                    byte[] screenshot = screenshotDriver.getScreenshotAs(OutputType.BYTES); // save screenshot as array
                    Path directory = Paths.get("reports", "screenshots"); // /reports/screenshots
                    Files.createDirectories(directory); // create directory
                    String filename = scenario.getName() + screenshotCount++ + ".png"; // naming the file
                    Path screenshotPath = directory.resolve(filename); // combining path with filename
                    Files.write(screenshotPath, screenshot); // saving the screenshot
                } catch (IOException e) {
                    System.out.println("Could not save screenshot");
                }
            }
        }
    }
}
