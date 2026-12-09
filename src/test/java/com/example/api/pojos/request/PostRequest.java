package com.example.api.pojos.request;

import com.fasterxml.jackson.annotation.JsonInclude;

/**
 * Request body for creating or updating a post.
 * RestAssured serialises it to JSON with Jackson when passed to .body(...).
 * NON_NULL leaves out fields that are not set (useful for negative tests).
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public class PostRequest {

    private Integer userId;
    private String title;
    private String body;

    public PostRequest() {
    }

    public PostRequest(Integer userId, String title, String body) {
        this.userId = userId;
        this.title = title;
        this.body = body;
    }

    public Integer getUserId() {
        return userId;
    }

    public void setUserId(Integer userId) {
        this.userId = userId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getBody() {
        return body;
    }

    public void setBody(String body) {
        this.body = body;
    }

    @Override
    public String toString() {
        return "PostRequest{userId=" + userId + ", title='" + title + "', body='" + body + "'}";
    }
}
