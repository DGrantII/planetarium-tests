package com.revature.systemTests.steps;

import static com.revature.systemTests.hooks.Hooks.*;

import com.revature.systemTests.pom.Home;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import java.net.URISyntaxException;

import static org.junit.jupiter.api.Assertions.*;

public class PlanetSteps {
    Home home = pages.getHomePage();
    @Given("User logs in using credentials: {string}, {string}")
    public void login(String username, String password) {
        pages.getLoginPage().openLoginPage();
        pages.getLoginPage().login(username, password);
        home.waitForPageToLoad();
    }

    @When("User submits planet {string}")
    public void enterPlanet(String name) {
        home.selectOption("planet");
        home.enterPlanetInfo(name);
        home.submitForm();
    }

    @When("User submits planet {string} with image {string}")
    public void enterPlanetWithImage(String name, String path) {
        try {
            home.selectOption("planet");
            home.enterPlanetInfo(name, path);
            home.submitForm();
        } catch (URISyntaxException e) {
            fail("Test Error: " + e.getMessage());
        }
    }

    @Then("{string} should be {string}")
    public void checkingSubmission(String name, String expected) {
        if (expected.equals("valid")) {
            assertTrue(!home.getAlertStatus() && home.doesCelestialBodyExist(name));
        } else {
            assertTrue(home.getAlertStatus() || !home.doesCelestialBodyExist(name));
        }
        home.logout();
    }

    @Then("The planets and moons should have 'owner' ID: {string}")
    public void validateOwnership(String id) {
        assertTrue(home.checkCelestialBodyOwner(id));
        home.logout();
    }

    @When("User deletes planet {string}")
    public void deletePlanet(String name) {
        home.selectOption("planet");
        home.enterCelestialBodyToDelete(name);
        home.deleteCelestialBody();
    }

    @Then("Deletion of {string} should be {string}")
    public void checkingDeletion(String name, String expected) {
        if (expected.equals("valid")) {
            assertTrue(!home.getAlertStatus() && !home.doesCelestialBodyExist(name));
        } else {
            assertTrue(home.getAlertStatus() && !home.doesCelestialBodyExist(name));
        }
        home.logout();
    }
}
