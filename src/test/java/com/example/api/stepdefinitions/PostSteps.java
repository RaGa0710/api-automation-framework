package com.example.api.stepdefinitions;

import com.example.api.clients.PostClient;
import com.example.api.hooks.Hooks;
import com.example.api.pojos.request.PostRequest;
import com.example.api.pojos.response.PostResponse;
import com.example.api.utils.TestDataFactory;
import com.example.api.utils.TestDataReader;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.restassured.response.Response;
import net.serenitybdd.core.Serenity;
import net.serenitybdd.rest.SerenityRest;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.everyItem;

/** Step definitions for the posts API. They call PostClient and check the results. */
public class PostSteps {

    private static final String POST_REQUEST = "postRequest";

    private final PostClient postClient = new PostClient();

    // ---------- Building the request body (POJO) ----------

    @Given("a new post from user {int} with title {string}")
    public void aNewPostFromUserWithTitle(int userId, String title) {
        rememberRequest(new PostRequest(userId, title, "Created by the API automation framework"));
    }

    @Given("a new post with random data")
    public void aNewPostWithRandomData() {
        rememberRequest(TestDataFactory.randomPost());
    }

    @Given("a new post from user {int} with random data")
    public void aNewPostFromUserWithRandomData(int userId) {
        rememberRequest(TestDataFactory.randomPostForUser(userId));
    }

    @Given("a new post loaded from {string}")
    public void aNewPostLoadedFrom(String testDataFile) {
        PostRequest post = TestDataReader.read(testDataFile, PostRequest.class);
        post.setTitle(post.getTitle() + " - " + TestDataFactory.titleOfLength(8)); // unique data on every run
        rememberRequest(post);
    }

    @Given("a new post with the following details:")
    public void aNewPostWithDetails(Map<String, String> details) {
        rememberRequest(new PostRequest(
                Integer.valueOf(details.get("userId")),
                details.get("title"),
                details.get("body")));
    }

    // ---------- Calls ----------

    @When("I request the post with id {int}")
    public void iRequestThePostWithId(int id) {
        postClient.getPost(id);
    }

    @When("I request the post with id {int} without a token")
    public void iRequestThePostWithoutAToken(int id) {
        postClient.getPostWithoutToken(id);
    }

    @When("I request all posts for user {int}")
    public void iRequestAllPostsForUser(int userId) {
        postClient.getPostsByUser(userId);
    }

    @When("I create the post")
    public void iCreateThePost() {
        Response response = postClient.createPost(savedRequest());
        if (response.statusCode() == 201) {
            Serenity.setSessionVariable(Hooks.CREATED_POST_ID).to(response.path("id"));
        }
    }

    @When("I update post {int} with title {string}")
    public void iUpdatePostWithTitle(int id, String title) {
        PostRequest update = new PostRequest(1, title, "Updated by the API automation framework");
        rememberRequest(update);
        postClient.updatePost(id, update);
    }

    @When("I delete post {int}")
    public void iDeletePost(int id) {
        postClient.deletePost(id);
    }

    // ---------- Checks ----------

    @Then("the post should have id {int} and user id {int}")
    public void thePostShouldHaveIdAndUserId(int id, int userId) {
        PostResponse post = lastResponse().as(PostResponse.class); // deserialisation into a POJO
        assertThat(post.getId()).isEqualTo(id);
        assertThat(post.getUserId()).isEqualTo(userId);
        assertThat(post.getTitle()).isNotBlank();
    }

    @Then("the response should contain {int} posts")
    public void theResponseShouldContainPosts(int expectedCount) {
        List<PostResponse> posts = lastResponse().jsonPath().getList("$", PostResponse.class);
        assertThat(posts).hasSize(expectedCount);
    }

    @Then("every post in the response should belong to user {int}")
    public void everyPostShouldBelongToUser(int userId) {
        List<Integer> userIds = lastResponse().jsonPath().getList("userId", Integer.class);
        assertThat(userIds).as("posts returned").isNotEmpty(); // can't pass with an empty list
        lastResponse().then().body("userId", everyItem(equalTo(userId)));
    }

    @Then("the created post should match the request")
    public void theCreatedPostShouldMatchTheRequest() {
        PostRequest sent = savedRequest();
        PostResponse created = lastResponse().as(PostResponse.class);

        assertThat(created.getId()).as("generated id").isNotNull();
        assertThat(created.getUserId()).isEqualTo(sent.getUserId());
        assertThat(created.getTitle()).isEqualTo(sent.getTitle());
        assertThat(created.getBody()).isEqualTo(sent.getBody());
    }

    @Then("the post title should be {string}")
    public void thePostTitleShouldBe(String expectedTitle) {
        assertThat(lastResponse().as(PostResponse.class).getTitle()).isEqualTo(expectedTitle);
    }

    // ---------- Helpers: share data between steps via Serenity session variables ----------

    private void rememberRequest(PostRequest request) {
        Serenity.setSessionVariable(POST_REQUEST).to(request);
    }

    private PostRequest savedRequest() {
        return Serenity.sessionVariableCalled(POST_REQUEST);
    }

    private Response lastResponse() {
        return SerenityRest.lastResponse();
    }
}
