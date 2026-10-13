package io.github.neoZanders.stockit.integrationtest.util;

import io.restassured.response.ValidatableResponse;
import org.hamcrest.Matcher;

import static org.hamcrest.Matchers.allOf;
import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.hamcrest.Matchers.lessThan;

public class ApiResponseAssertions {

    private final ValidatableResponse response;

    public ApiResponseAssertions(ValidatableResponse response) {
        this.response = response;
    }

    public ApiResponseAssertions assertSuccess() {
        response.statusCode(
                allOf(
                        greaterThanOrEqualTo(200),
                        lessThan(300)
                )
        );

        return this;
    }

    public ApiResponseAssertions assertBadRequest() {
        response.statusCode(400);
        return this;
    }

    public ApiResponseAssertions assertUnauthorized() {
        response.statusCode(401);
        return this;
    }

    public ApiResponseAssertions assertForbidden() {
        response.statusCode(403);
        return this;
    }

    public ApiResponseAssertions assertNotFound() {
        response.statusCode(404);
        return this;
    }

    public <T> ApiResponseAssertions body(
            String jsonPath,
            Matcher<? super T> matcher
    ) {
        response.body(jsonPath, matcher);
        return this;
    }

    public ValidatableResponse raw() {
        return response;
    }
}
