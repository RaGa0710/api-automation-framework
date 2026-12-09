package com.example.api.clients;

import com.example.api.pojos.request.PostRequest;
import io.restassured.response.Response;

/**
 * Client for the posts API. One method per call, so step definitions stay short
 * and an endpoint change is fixed in one place.
 */
public class PostClient extends BaseApi {

    private static final String POSTS = "/posts";
    private static final String POST_BY_ID = "/posts/{id}";

    public Response getPost(int id) {
        return request().pathParam("id", id).get(POST_BY_ID);
    }

    public Response getPostWithoutToken(int id) {
        return requestWithoutAuth().pathParam("id", id).get(POST_BY_ID);
    }

    public Response getPostsByUser(int userId) {
        return request().queryParam("userId", userId).get(POSTS);
    }

    public Response createPost(PostRequest post) {
        return request().body(post).post(POSTS);
    }

    public Response updatePost(int id, PostRequest post) {
        return request().pathParam("id", id).body(post).put(POST_BY_ID);
    }

    public Response deletePost(int id) {
        return request().pathParam("id", id).delete(POST_BY_ID);
    }
}
