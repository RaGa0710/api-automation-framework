package com.example.api.utils;

import com.example.api.pojos.request.PostRequest;
import net.datafaker.Faker;

import java.util.Locale;

/**
 * Builds random but realistic test data with Datafaker, so every run sends new values.
 * That keeps tests independent (no clashes in parallel runs or on re-runs)
 * and catches bugs that fixed data would miss.
 */
public final class TestDataFactory {

    private static final Faker FAKER = new Faker(Locale.UK);

    private TestDataFactory() {
    }

    /** A post with a random existing user (1 to 10), a random title and a random body. */
    public static PostRequest randomPost() {
        return new PostRequest(
                FAKER.number().numberBetween(1, 11),
                FAKER.lorem().sentence(5),
                FAKER.lorem().paragraph(2));
    }

    /** A post for a given user, with a random title and body. */
    public static PostRequest randomPostForUser(int userId) {
        PostRequest post = randomPost();
        post.setUserId(userId);
        return post;
    }

    /** A title of exactly the given length, for boundary tests (e.g. the maximum allowed length). */
    public static String titleOfLength(int length) {
        return FAKER.lorem().characters(length);
    }

    /** Other examples of what Faker can generate for test data. */
    public static String randomEmail() {
        return FAKER.internet().emailAddress();
    }

    public static String randomFullName() {
        return FAKER.name().fullName();
    }

    public static String randomUkPostcode() {
        return FAKER.address().zipCode();
    }
}
