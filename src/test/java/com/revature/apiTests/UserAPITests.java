package com.revature.apiTests;

import com.revature.planetarium.utility.test.Utility;
import io.restassured.RestAssured;
import io.restassured.filter.session.SessionFilter;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvFileSource;
import org.junit.jupiter.params.provider.CsvSource;

import static io.restassured.RestAssured.*;
import static org.hamcrest.Matchers.*;

public class UserAPITests  extends APISuite {

    // Login Endpoint testing (TE-86)-----------------------------------------------------------------------------------
    @Test
    public void happyLogin() {
        // Test data
        String body = """
                {"username": "Batman", "password":"Iamthenight1939"}""";

        // Setting headers and body
        given()
                .contentType(ContentType.JSON)
                .body(body)
        // Sending request
        .when().post("/login")
        // Validating response has an id, matches the username, and does not have a value in password
        .then()
                .statusCode(200)
                .body("id", notNullValue())
                .body("username", equalTo("Batman"))
                .body("password", nullValue());
    }

    @ParameterizedTest
    @CsvSource({
            "Batman, WrongPassword",
            "WrongUsername, Iamthenight1939"
    })
    public void sadLogin(String username, String password) {
        // Test data
        String body = """
                {"username": "%s", "password": "%s"}""".formatted(username, password);

        // Setting headers and body
        given()
                .contentType(ContentType.JSON)
                .body(body)
        // Sending request
        .when().post("/login")
        // Validating response isn't successful body contains "Invalid credentials"
        .then()
                .statusCode(400)
                .body(equalTo("Invalid credentials"));
    }

    // Register Endpoint testing (TE-87)--------------------------------------------------------------------------------
    @ParameterizedTest
    @CsvFileSource(resources = "/testData/happyUserCreation.csv", numLinesToSkip = 1)
    public void happyRegister(String username, String password) {
        // Test data
        String body = """
                {"username": "%s", "password": "%s"}""".formatted(username, password);

        // Setting headers and body
        given()
                .contentType(ContentType.JSON)
                .body(body)
        // Sending request
        .when().post("/register")
        // Validating response is successful and body contains "User created successfully"
        .then()
                .statusCode(201)
                .body(equalTo("User created successfully"));
    }

    @ParameterizedTest
    @CsvFileSource(resources = "/testData/sadUserCreation2.csv", numLinesToSkip = 1)
    public void sadRegister(String username, String password, String message) {
        // Test data
        String body = """
                {"username": "%s", "password": "%s"}""".formatted(username, password);

        // Setting headers and body
        given()
                .contentType(ContentType.JSON)
                .body(body)
        // Sending request
        .when().post("/register")
        // Validating response is not successful and error message matches
        .then()
                .statusCode(400)
                .body(equalTo(message));
    }

    // Logout Endpoint test (TE-88)--------------------------------------------------------------------------------------
    @Test
    public void logoutWithLogin() {
        // Logging in first and saving session cookie
        SessionFilter session = new SessionFilter();
        String body = """
                {"username": "Batman", "password":"Iamthenight1939"}""";
        given().filter(session).contentType(ContentType.JSON).body(body)
                .when().post("/login")
                .then().statusCode(200);

        // Setting headers
        given().filter(session)
        // Sending request
        .when().post("/logout")
        // Validating status code and response message
        .then()
                .statusCode(401)
                .body(equalTo("Logged out"));
    }

    @Test
    public void logoutWithoutLogin() {
        // Setting headers
        given()
        // Sending request
        .when().post("/logout")
        // Validating status code and response message
        .then()
                .statusCode(401)
                .body(equalTo("Logged out"));
    }
}
