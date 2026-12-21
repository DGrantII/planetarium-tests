package com.revature;

import org.junit.platform.suite.api.*;

import static io.cucumber.core.options.Constants.GLUE_PROPERTY_NAME;
import static io.cucumber.core.options.Constants.PLUGIN_PROPERTY_NAME;

/** Runs this branch's planet feature; Chrome setup lives in hooks/Hooks.java. */
@Suite
@IncludeEngines("cucumber")
@SelectClasspathResource("features")
@ConfigurationParameter(key = GLUE_PROPERTY_NAME, value = "com.revature.systemTests.steps,com.revature.systemTests.hooks")
@ConfigurationParameter(key = PLUGIN_PROPERTY_NAME,
        value = "pretty, html:reports/cucumber-report.html, junit:reports/cucumber-report.xml")
public class E2ETestSuite {}
