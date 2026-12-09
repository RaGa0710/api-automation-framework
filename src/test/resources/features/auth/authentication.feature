@auth @regression @negative
Feature: Authentication
  Requests must carry a valid token.
  These scenarios are skipped automatically when auth.enabled=false for the environment.

  Background:
    Given the API is configured for the current environment
    And authentication is enabled for this environment

  Scenario: A request without a token is rejected
    When I request the post with id 1 without a token
    Then the response status code should be 401
