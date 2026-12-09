package com.example.api.hooks;

import com.example.api.clients.PostClient;
import com.example.api.utils.ConfigReader;
import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.Scenario;
import net.serenitybdd.core.Serenity;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Technical setup and clean-up that the business doesn't need to see in the feature files.
 * (Readable shared steps go in the feature file's Background instead.)
 */
public class Hooks {

    public static final String CREATED_POST_ID = "createdPostId";
    private static final Logger LOG = LoggerFactory.getLogger(Hooks.class);

    @Before(order = 0)
    public void logScenario(Scenario scenario) {
        LOG.info("Running '{}' on environment '{}' ({})",
                scenario.getName(), ConfigReader.environment(), ConfigReader.get("base.uri"));
    }

    /** Deletes any record the scenario created, so tests stay independent and re-runnable. */
    @After
    public void cleanUpCreatedData() {
        if (Serenity.hasASessionVariableCalled(CREATED_POST_ID)) {
            Integer id = Serenity.sessionVariableCalled(CREATED_POST_ID);
            if (id != null) {
                new PostClient().deletePost(id);
                LOG.info("Cleaned up post {}", id);
            }
        }
    }
}
