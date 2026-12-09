@posts @regression
Feature: Retrieve posts
  As an API consumer
  I want to read posts
  So that I can display them to users

  Background:
    Given the API is configured for the current environment
    And I am an authorised API user

  @smoke
  Scenario: Get a single post by id
    When I request the post with id 1
    Then the response status code should be 200
    And the post should have id 1 and user id 1
    And the response should match the "post-schema" schema
    And the response time should be within the agreed limit

  Scenario: Get all posts for a user
    When I request all posts for user 1
    Then the response status code should be 200
    And the response should contain 10 posts
    And every post in the response should belong to user 1

  @negative
  Scenario Outline: Requesting a post that does not exist returns <status>
    When I request the post with id <id>
    Then the response status code should be <status>

    Examples:
      | id    | status |
      | 0     | 404    |
      | 99999 | 404    |
