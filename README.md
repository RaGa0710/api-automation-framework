# API Automation Framework

Maven project using **RestAssured** (Java 17), **Cucumber** (BDD) and **Serenity** (reporting), with
per-environment config, a token manager, request/response POJOs and a parameterised Jenkinsfile.

The demo tests run against the free public API **https://jsonplaceholder.typicode.com**, so the project
works straight away. Point `base.uri` at your own API to use it for real.

## Folder structure

```
api-automation-framework/
├── pom.xml                          Dependencies and plugins
├── Jenkinsfile                      CI pipeline with environment and test-suite choices
├── README.md
└── src/test/
    ├── java/com/example/api/
    │   ├── runners/
    │   │   └── CucumberTestSuite.java       Cucumber runner (JUnit 5 platform)
    │   ├── stepdefinitions/
    │   │   ├── CommonSteps.java             Background, status, schema, response-time steps
    │   │   └── PostSteps.java               Steps for the posts API
    │   ├── hooks/
    │   │   └── Hooks.java                   @Before / @After (logging, clean-up)
    │   ├── clients/
    │   │   ├── BaseApi.java                 Shared request spec: base URI, headers, auth
    │   │   └── PostClient.java              One class per API: the RestAssured calls
    │   ├── pojos/
    │   │   ├── request/PostRequest.java     Request body POJO
    │   │   ├── response/PostResponse.java   Response body POJO
    │   │   └── auth/TokenResponse.java      OAuth token response POJO
    │   └── utils/
    │       ├── ConfigReader.java            Loads config/<env>.properties (chosen with -Denv)
    │       ├── TokenManager.java            Gets, caches and refreshes the OAuth token
    │       ├── AuthFilter.java              Adds the Bearer token to every request, retries once on 401
    │       ├── TestDataReader.java          Reads JSON test data into POJOs
    │       └── TestDataFactory.java         Random test data with Datafaker (Faker)
    └── resources/
        ├── features/
        │   ├── posts/get_posts.feature      GET scenarios (Background, Scenario Outline)
        │   ├── posts/manage_posts.feature   POST/PUT/DELETE (data table, JSON file, outline)
        │   └── auth/authentication.feature  401 checks (runs only when auth is enabled)
        ├── testdata/new_post.json           Request body test data
        ├── schemas/post-schema.json         JSON schema for a post
        ├── config/
        │   ├── sit.properties
        │   ├── uat.properties
        │   └── preprod.properties
        ├── serenity.conf                    Serenity settings (report name, logging)
        └── junit-platform.properties        Cucumber engine settings
```

After a run, the report is in `target/site/serenity/index.html`.

## Running locally

Needs Java 17 and Maven 3.9.

```bash
# Everything except @ignore, on SIT (the default)
mvn clean verify

# Smoke tests on UAT
mvn clean verify -Denv=uat "-Dcucumber.filter.tags=@smoke"

# Regression without negative tests on pre-prod
mvn clean verify -Denv=preprod "-Dcucumber.filter.tags=@regression and not @negative"
```

Do not pass an empty `-Dcucumber.filter.tags=`. Leave it out to run everything.

## Random test data (Faker)

`TestDataFactory` uses **Datafaker** (`net.datafaker`, the maintained successor of java-faker) to build
random but realistic request bodies, so every run sends new values:

```java
PostRequest post = TestDataFactory.randomPost();          // random user, title and body
PostRequest mine = TestDataFactory.randomPostForUser(3);  // random title and body for user 3
String email     = TestDataFactory.randomEmail();         // also names, postcodes, numbers...
```

Random data keeps tests independent (no clashes on re-runs or parallel runs) and finds bugs fixed data
would miss. The values sent are shown in the Serenity report, so a failure can still be reproduced.

## Tags

| Tag | Meaning |
|---|---|
| `@smoke` | Quick checks run after every deployment |
| `@regression` | Full regression pack |
| `@posts` | Everything for the posts API |
| `@negative` | Negative and boundary tests |
| `@auth` | Authentication checks (skipped automatically when `auth.enabled=false`) |
| `@ignore` | Excluded by default |

## Environments

Each environment has its own file in `src/test/resources/config/`. To add one (for example `dev`):

1. Copy `sit.properties` to `dev.properties` and change the values.
2. Add `'dev'` to the `ENVIRONMENT` choices in the Jenkinsfile.
3. Run with `-Denv=dev`.

Any value can also be overridden on the command line, e.g. `-Dbase.uri=https://my-api`.

## Authentication (TokenManager)

Set `auth.enabled=true` in the environment file and fill in `auth.token.url` and `auth.scope`.
The client ID and secret are **never stored in the code**: they come from the environment variables
`API_CLIENT_ID` and `API_CLIENT_SECRET` (in Jenkins, the credentials `api-client-id` and `api-client-secret`).

How it works:

* `TokenManager.getToken()` returns the cached token, or fetches a new one (OAuth 2.0 client credentials)
  if it is missing or expires within 60 seconds. It is `synchronized`, so parallel threads don't refresh at once.
* `AuthFilter` adds `Authorization: Bearer <token>` to every request built by `BaseApi`, and if a call
  still gets a 401 it forces one refresh and retries once.
* The token call uses plain RestAssured (not SerenityRest), so secrets are not written to the report.

## Jenkins

Create a **Pipeline** job pointing at this repository (Pipeline script from SCM, script path `Jenkinsfile`).
Then use **Build with Parameters**:

* `ENVIRONMENT`: sit, uat or preprod
* `TEST_SUITE`: smoke, regression, posts, negative, auth, or custom
* `CUSTOM_TAGS`: any tag expression when `TEST_SUITE` is custom
* `USE_API_CREDENTIALS`: tick when the environment uses auth

Jenkins needs a JDK tool named `JDK-17`, a Maven tool named `Maven-3.9`, and the HTML Publisher plugin.
Failed tests mark the build **UNSTABLE**, and the Serenity report is published on the build page either way.
On a Windows agent, replace `sh` with `bat`.

## Notes about the demo API

JSONPlaceholder is a fake API: it returns realistic responses but does not really save data, and it has
no authentication. That is why the delete test expects 200 (many real APIs return 204), and why the
`@auth` scenarios are skipped until you point the framework at an API that has `auth.enabled=true`.
