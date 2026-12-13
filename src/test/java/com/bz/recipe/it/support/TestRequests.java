package com.bz.recipe.it.support;

import io.restassured.RestAssured;
import io.restassured.specification.RequestSpecification;

public final class TestRequests {

    private TestRequests() {
    }

    public static RequestSpecification givenReader() {
        return givenUser(TestUsers.READER_USER);
    }

    public static RequestSpecification givenUser(
        String userId
    ) {
        return authenticatedAs(TestIdentityProvider.bearerToken(userId));
    }

    public static RequestSpecification givenAdmin() {
        return authenticatedAs(TestIdentityProvider.bearerToken(TestUsers.ADMIN_USER, "ADMIN"));
    }

    private static RequestSpecification authenticatedAs(
        String token
    ) {
        return RestAssured.given().header("Authorization", "Bearer " + token);
    }
}
