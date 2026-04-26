package com.orderpaymentsystem.orderservice.bdd;

import org.junit.platform.suite.api.ConfigurationParameter;
import org.junit.platform.suite.api.IncludeEngines;
import org.junit.platform.suite.api.SelectClasspathResource;
import org.junit.platform.suite.api.Suite;

import static io.cucumber.junit.platform.engine.Constants.*;

/**
 * Cucumber Test Runner for BDD (Behavior-Driven Development) tests.
 * Discovers all .feature files in the 'features' resource directory.
 * Run with: mvn test -Dtest=CucumberRunner
 *
 * Requires: Order Service running on localhost:8082
 */
@Suite
@IncludeEngines("cucumber")
@SelectClasspathResource("features")
@ConfigurationParameter(key = PLUGIN_PROPERTY_NAME, value = "pretty, html:target/cucumber-report.html, json:target/cucumber-report.json")
@ConfigurationParameter(key = GLUE_PROPERTY_NAME, value = "com.orderpaymentsystem.orderservice.bdd")
public class CucumberRunner {
    // This class is intentionally empty.
    // Cucumber uses annotations to discover feature files and step definitions.
}
