package com.example.api.utils;

import io.restassured.filter.Filter;
import io.restassured.filter.FilterContext;
import io.restassured.response.Response;
import io.restassured.specification.FilterableRequestSpecification;
import io.restassured.specification.FilterableResponseSpecification;

/**
 * Adds "Authorization: Bearer &lt;token&gt;" to every request.
 * Runs on each call (unlike a header set once in a spec), so it always uses a fresh token.
 * If a call still returns 401, it refreshes the token once and retries once.
 */
public class AuthFilter implements Filter {

    @Override
    public Response filter(FilterableRequestSpecification request,
                           FilterableResponseSpecification response,
                           FilterContext context) {
        request.replaceHeader("Authorization", "Bearer " + TokenManager.getToken());
        Response result = context.next(request, response);

        if (result.statusCode() == 401) {
            TokenManager.invalidate();
            request.replaceHeader("Authorization", "Bearer " + TokenManager.getToken());
            result = context.next(request, response);
        }
        return result;
    }
}
