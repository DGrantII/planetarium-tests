package com.revature;

import com.revature.apiTests.MoonAPITests;
import com.revature.apiTests.PlanetAPITests;
import com.revature.apiTests.UserAPITests;
import com.revature.utility.ApplicationLifecycle;
import io.restassured.RestAssured;
import org.junit.platform.suite.api.AfterSuite;
import org.junit.platform.suite.api.BeforeSuite;
import org.junit.platform.suite.api.SelectClasses;
import org.junit.platform.suite.api.Suite;

@Suite
@SelectClasses({
        UserAPITests.class,
        MoonAPITests.class,
        PlanetAPITests.class
})
public class APITestSuite {

    @BeforeSuite
    static void startApplication() {
        RestAssured.baseURI = "http://localhost:8080";
        ApplicationLifecycle.start();
        ApplicationLifecycle.waitUntilReady();
    }

    @AfterSuite
    static void stopApplication() {
        ApplicationLifecycle.stop();
    }
}
