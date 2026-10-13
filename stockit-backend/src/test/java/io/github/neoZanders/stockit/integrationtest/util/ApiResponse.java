package io.github.neoZanders.stockit.integrationtest.util;

import io.restassured.response.Response;

public class ApiResponse {

    private final Response response;

    public ApiResponse(Response response) {
        this.response = response;
    }

    public ApiResponseAssertions then() {
        return new ApiResponseAssertions(response.then());
    }

    public Response raw() {
        return response;
    }
}
