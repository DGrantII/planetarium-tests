package com.revature.apiTests;

import com.revature.planetarium.entities.User;
import com.revature.planetarium.utility.test.Utility;
import com.revature.utility.Image;
import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvFileSource;
import org.junit.jupiter.params.provider.CsvSource;

import java.io.IOException;

import static io.restassured.RestAssured.*;
import static org.hamcrest.Matchers.*;

public class PlanetAPITests {
    private String sessionCookie;
    private int userId = 0;

    // Setting the Base URI
    @BeforeAll
    public static void setup() {
        RestAssured.baseURI = "http://localhost:8080";
    }

    // Resetting the database
    @BeforeEach
    public void resetDB() throws Exception {
        Utility.resetTestDatabase();
    }

    // Logging out and clearing cookies and user info
    @AfterEach
    public void logout() {
        if (userId != 0) {
            // Setting headers
            given().when().post("/logout")
                    .then()
                    .statusCode(401)
                    .body(equalTo("Logged out"));

            sessionCookie = null;
            userId = 0;
        }
    }

    private void loginAsBatman() {
        // The test credentials
        String body = """
                {"username": "Batman", "password":"Iamthenight1939"}""";

        // Sending request and saving response
        Response response = given().contentType(ContentType.JSON).body(body).when().post("/login");

        // Extracting session cookie
        sessionCookie = response.cookies().get("JSESSIONID");

        // Extracting user ID
        var user = response.body().as(User.class);
        userId = user.getId();
    }

    private void loginAsSuperman() {
        // The test credentials
        String body = """
                {"username": "Superman", "password":"Iamop1938"}""";

        // Sending request and saving response
        Response response = given().contentType(ContentType.JSON).body(body).when().post("/login");

        // Extracting session cookie
        sessionCookie = response.cookies().get("JSESSIONID");

        // Extracting user ID
        var user = response.body().as(User.class);
        userId = user.getId();
    }

    // Get Planets by Owner ID Endpoint tests (TE-89)-------------------------------------------------------------------
    @Test
    public void happyGetPlanets() {
        // Logging in
        loginAsBatman();

        // Test URL
        String url = "/planetarium/user/%d/planet".formatted(userId);

        // Setting headers
        given().cookie("JSESSIONID", sessionCookie)
        // Sending request
        .when().get(url)
        // Validating response is successful and contains planet object
        .then()
                .statusCode(200)
                .body("[0].planetId", notNullValue())
                .body("[0].planetName", notNullValue())
                .body("[0].ownerId", equalTo(userId));
    }

    // Attempting to get planets without logging in
    @Test
    public void sadGetPlanets() {
        // Test URL
        String url = "/planetarium/user/2/planet";

        // Sending request and validating the response is unsuccessful
        given().when().get(url).then().statusCode(401);
    }

    // Logging in as one user, but trying to get planets belonging to another
    @Test
    public void sadGetPlanets2() {
        // Logging in
        loginAsSuperman();

        // Test URL
        String url = "/planetarium/user/1/planet";

        // Setting headers
        given().cookie("JSESSIONID", sessionCookie)
        // Sending request
        .when().get(url)
        // Validating response is successful and contains planet object
        .then().statusCode(401);
    }

    // Create Planet Endpoint tests (TE-90)-----------------------------------------------------------------------------
    @ParameterizedTest
    @CsvFileSource(resources = "/testData/happyPlanetCreation.csv", numLinesToSkip = 1)
    public void happyCreatePlanet(String planetName, int ownerId, String filename) {
        // Logging in
        loginAsBatman();

        // Test URL
        String url = "/planetarium/user/%d/planet".formatted(userId);

        try {
            String body1 = """
            {"planetName": "%s","ownerId": "%d\"""".formatted(planetName, ownerId);

            // Adding image if test data has image
            String image = "";
            if (filename != null) {
                image = ",\"imageData\": \"" + Image.convertImageToBase64String(filename) + "\"";
            }

            // Second half of body
            String body2 = "}";

            // Setting headers
            given()
                    .cookie("JSESSIONID", sessionCookie)
                    .body(body1 + image + body2)
            // Sending request
            .when().post(url)
            // Validating response is successful
            .then().statusCode(201);
        } catch (IOException e) {
            Assertions.fail("Test Error: something went wrong inputting the image");
        }
    }

    @ParameterizedTest
    @CsvFileSource(resources = "/testData/sadPlanetCreation2.csv", numLinesToSkip = 1)
    public void sadCreatePlanet(String planetName, int ownerId, String filename, String message) {
        // Logging in
        loginAsBatman();

        // Test URL
        String url = "/planetarium/user/%d/planet".formatted(userId);

        // Checking planetName
        if (planetName == null) {
            planetName = "";
        }

        try {
            String body1 = """
            {"planetName": "%s","ownerId": "%d\"""".formatted(planetName, ownerId);

            // Adding image if test data has image
            String image = "";
            if (filename != null) {
                image = ",\"imageData\": \"" + Image.convertImageToBase64String(filename) + "\"";
            }

            // Second half of body
            String body2 = "}";

            // Setting headers
            given()
                    .cookie("JSESSIONID", sessionCookie)
                    .body(body1 + image + body2)
            // Sending request
            .when().post(url)
            // Validating response is successful
            .then()
                    .statusCode(400)
                    .body(equalTo(message));
        } catch (IOException e) {
            Assertions.fail("Test Error: something went wrong inputting the image");
        }
    }

    // Attempting to create a planet without logging in
    @Test
    public void sadCreatePlanet2() {
        // Test URL
        String url = "/planetarium/user/1/planet";

        String body = """
            {"planetName": "Mobius","ownerId": "1"}""";

        // Setting headers
        given().body(body)
        // Sending request
        .when().post(url)
        // Validating response is not successful
       .then().statusCode(401);
    }

    // Logging in as one user, but trying to create a planet as another user
    @Test
    public void sadCreatePlanet3() {
        // Logging in
        loginAsSuperman();

        // Test URL
        String url = "/planetarium/user/1/planet";

        String body = """
            {"planetName": "Mobius","ownerId": "1"}""";

        // Setting headers
        given()
                .cookie("JSESSIONID", sessionCookie)
                .body(body)
        // Sending request
        .when().post(url)
        // Validating response is not successful
        .then().statusCode(401);
    }

    // Delete Planet Endpoint tests (TE-91)-----------------------------------------------------------------------------
    @Test
    public void happyDeletePlanet() {
        // Logging in
        loginAsBatman();

        // Test URL
        String url = "/planetarium/user/%d/planet/Earth".formatted(userId);

        // Setting headers
        given().cookie("JSESSIONID", sessionCookie)
        // Sending request
        .when().delete(url)
        // Validating response is successful
        .then().statusCode(204);
    }

    @ParameterizedTest
    @CsvSource({
            "K-5",
            "Mars",
            "Luna"
    })
    public void sadDeletePlanet(String planetName) {
        // Logging in
        loginAsBatman();

        // Test URL
        String url = "/planetarium/user/%d/planet/%s".formatted(userId, planetName);

        // Setting headers
        given().cookie("JSESSIONID", sessionCookie)
        // Sending request
        .when().delete(url)
        // Validating response is successful
        .then()
                .statusCode(400)
                .body(equalTo("Invalid planet name"));
    }

    // Attempting to delete a planet without logging in
    @Test
    public void sadDeletePlanet2() {
        // Test URL
        String url = "/planetarium/user/1/planet/Earth";

        // Sending request and checking result
        given().when().delete(url).then().statusCode(401);
    }

    // Logging in as one user, but deleting a planet as another user
    @Test
    public void sadDeletePlanet3() {
        // Logging in
        loginAsBatman();

        // Test URL
        String url = "/planetarium/user/2/planet/Mars";

        // Setting headers
        given().cookie("JSESSIONID", sessionCookie)
        // Sending request
        .when().delete(url)
        // Validating response is not successful
        .then().statusCode(401);
    }
}
