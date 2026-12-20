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

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

public class MoonAPITests {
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

    // Get Moons by User ID Endpoint tests (TE-92)----------------------------------------------------------------------
    @Test
    public void happyGetMoons() {
        // Logging in
        loginAsBatman();

        // Test URL
        String url = "/planetarium/user/%d/moon".formatted(userId);

        // Setting headers
        given().cookie("JSESSIONID", sessionCookie)
        // Sending request
        .when().get(url)
        //Validating response is successful and contains moon object
        .then()
                .statusCode(200)
                .body("[0].moonId", notNullValue())
                .body("[0].moonName", notNullValue())
                .body("[0].ownerId", notNullValue());
    }

    // Attempting to get moons without logging in
    @Test
    public void sadGetMoons() {
        // Test URL
        String url = "/planetarium/user/1/moon";

        // Sending request and validating the response is unsuccessful
        given().when().get(url).then().statusCode(401);
    }

    // Logging in as one user but trying to get moons belonging to another
    @Test
    public void sadGetMoons2() {
        // Logging in
        loginAsSuperman();

        // Test URL
        String url = "/planetarium/user/1/moon";

        // Setting headers
        given().cookie("JSESSIONID", sessionCookie)
        // Sending request
        .when().get(url)
        // Validating response is successful and contains planet object
        .then().statusCode(401);
    }

    // Create Moon Endpoint tests (TE-93)-------------------------------------------------------------------------------
    @ParameterizedTest
    @CsvFileSource(resources = "/testData/happyMoonCreation.csv", numLinesToSkip = 1)
    public void happyCreateMoon(String moonName, int ownerId, String filename) {
        // Logging in
        loginAsBatman();

        // Test URL
        String url = "/planetarium/planet/%d/moon".formatted(ownerId);

        try {
            // First part of body
            String body1 = """
                    {"moonName": "%s", "ownerId": "%d\"""".formatted(moonName, ownerId);

            // Adding image if test data has image
            String image = "";
            if (filename != null) {
                image = ",\"imageData\": \"" + Image.convertImageToBase64String(filename) + "\"";
            }

            // Second part of body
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
    @CsvFileSource(resources = "/testData/sadMoonCreation2.csv", numLinesToSkip = 1)
    public void sadCreateMoon(String moonName, int ownerId, String filename, String message) {
        // Logging in
        loginAsBatman();

        // Test URL
        String url = "/planetarium/planet/%d/moon".formatted(ownerId);

        // Checking moonName
        if (moonName == null) {
            moonName = "";
        }

        try {
            // First part of body
            String body1 = """
                    {"moonName": "%s", "ownerId": "%d\"""".formatted(moonName, ownerId);

            // Adding image if test data has image
            String image = "";
            if (filename != null) {
                image = ",\"imageData\": \"" + Image.convertImageToBase64String(filename) + "\"";
            }

            // Second part of body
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

    // Attempting to create a moon without logging in
    @Test
    public void sadCreateMoon2() {
        // Test URL
        String url = "/planetarium/planet/1/moon";

        String body = """
                {"moonName": "Triton", "ownerId": "1"}""";

        // Setting headers
        given().body(body)
        // Sending request
        .when().post(url)
        // Validating response is not successful
        .then().statusCode(401);
    }

    // Logging in as one user, but trying to create a moon as another user
    @Test
    public void sadCreateMoon3() {
        // Logging in
        loginAsSuperman();

        // Test URL
        String url = "/planetarium/planet/1/moon";

        String body = """
                {"moonName": "Triton", "ownerId": "1"}""";

        // Setting headers
        given()
                .cookie("JSESSIONID", sessionCookie)
                .body(body)
        // Sending request
        .when().post(url)
        // Validating response is not successful
        .then().statusCode(401);
    }

    // Delete Moon Endpoint tests (TE-94)-------------------------------------------------------------------------------
    @Test
    public void happyDeleteMoon() {
        // Logging in
        loginAsBatman();

        // Test URL
        String url = "/planetarium/moon/Luna";

        // Setting headers
        given().cookie("JSESSIONID", sessionCookie)
        // Sending request
        .when().delete(url)
        // Validating response is successful
        .then().statusCode(204);
    }

    @ParameterizedTest
    @CsvSource({
            "M-312,Could not delete the moon",
            "Titan,Invalid planet identifier",
            "Earth,Could not delete the moon"
    })
    public void sadDeleteMoon(String moonName, String message) {
        // Logging in
        loginAsBatman();

        // Test URL
        String url = "/planetarium/moon/%s".formatted(moonName);

        // Setting headers
        given().cookie("JSESSIONID", sessionCookie)
        // Sending request
        .when().delete(url)
        // Validating response is successful
        .then()
                .statusCode(400)
                .body(equalTo(message));
    }

    // Attempting to delet a moon without logging in
    @Test
    public void sadDeleteMoon2() {
        // Test URL
        String url = "/planetarium/moon/Luna";

        // Sending request and checking result
        given().when().delete(url).then().statusCode(401);
    }

    // Logging in as one user, but deleting a moon as another
    @Test
    public void sadDeleteMoon3() {
        // Logging in
        loginAsSuperman();

        // Test URL
        String url = "/planetarium/moon/Luna";

        // Setting headers
        given().cookie("JSESSIONID", sessionCookie)
        // Sending request
        .when().delete(url)
        // Validating response is not successful
        .then().statusCode(401);
    }
}
