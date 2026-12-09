package com.example.api.clients;

import com.example.api.utils.AuthFilter;
import com.example.api.utils.ConfigReader;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;
import net.serenitybdd.rest.SerenityRest;

/**
 * Shared setup for every API client: base URI, JSON headers and authentication.
 * SerenityRest is used so every request and response appears in the Serenity report.
 */
public abstract class BaseApi {

    /** Standard request: adds the Bearer token when auth.enabled=true for this environment. */
    protected RequestSpecification request() {
        RequestSpecBuilder builder = baseSpec();
        if (ConfigReader.getBoolean("auth.enabled")) {
            builder.addFilter(new AuthFilter());
        }
        return SerenityRest.given().spec(builder.build());
    }

    /** Request with no Authorization header, for negative auth tests (expect 401). */
    protected RequestSpecification requestWithoutAuth() {
        return SerenityRest.given().spec(baseSpec().build());
    }

    private RequestSpecBuilder baseSpec() {
        return new RequestSpecBuilder()
                .setBaseUri(ConfigReader.get("base.uri"))
                .setContentType(ContentType.JSON)
                .setAccept(ContentType.JSON);
    }
}
