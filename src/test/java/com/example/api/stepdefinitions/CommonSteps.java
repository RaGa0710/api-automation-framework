package com.example.api.stepdefinitions;

import com.example.api.utils.ConfigReader;
import com.example.api.utils.TokenManager;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.restassured.response.Response;
import net.serenitybdd.rest.SerenityRest;
import org.opentest4j.TestAbortedException;

import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static org.assertj.core.api.Assertions.assertThat;

/** Steps shared by every feature: Background setup and generic response checks. */
public class CommonSteps {

    // ---------- Background ----------

    @Given("the API is configured for the current environment")
    public void theApiIsConfigured() {
        assertThat(ConfigReader.get("base.uri"))
                .as("base.uri for environment " + ConfigReader.environment())
                .startsWith("http");
    }

    @Given("I am an authorised API user")
    public void iAmAnAuthorisedApiUser() {
        if (ConfigReader.getBoolean("auth.enabled")) {
            assertThat(TokenManager.getToken()).as("access token").isNotBlank();
        }
        // When auth.enabled=false (e.g. the public demo API) no token is needed.
    }

    @Given("authentication is enabled for this environment")
    public void authenticationIsEnabled() {
        if (!ConfigReader.getBoolean("auth.enabled")) {
            // Marks the scenario as skipped rather than failed
            throw new TestAbortedException("auth.enabled=false for '" + ConfigReader.environment() + "'");
        }
    }

    // ---------- Generic checks on the last response ----------

    @Then("the response status code should be {int}")
    public void theResponseStatusCodeShouldBe(int expectedStatus) {
        assertThat(lastResponse().statusCode()).as("HTTP status code").isEqualTo(expectedStatus);
    }

    @Then("the response should match the {string} schema")
    public void theResponseShouldMatchSchema(String schemaName) {
        lastResponse().then().body(matchesJsonSchemaInClasspath("schemas/" + schemaName + ".json"));
    }

    @Then("the response time should be within the agreed limit")
    public void theResponseTimeShouldBeWithinLimit() {
        long limit = ConfigReader.getLong("max.response.time.ms", 3000);
        assertThat(lastResponse().time()).as("response time (ms)").isLessThanOrEqualTo(limit);
    }

    private Response lastResponse() {
        return SerenityRest.lastResponse();
    }
}
