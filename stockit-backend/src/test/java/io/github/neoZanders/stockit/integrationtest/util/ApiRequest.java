package io.github.neoZanders.stockit.integrationtest.util;

import io.restassured.RestAssured;
import io.restassured.specification.RequestSpecification;

public class ApiRequest {

    private final RequestSpecification request;

    public ApiRequest(
            RequestSpecification baseRequestSpecification,
            String authorizationHeader
    ) {
        this.request = RestAssured
                .given()
                .spec(baseRequestSpecification);

        if (authorizationHeader != null) {
            this.request.header("Authorization", authorizationHeader);
        }
    }

    public ApiRequest param(String name, Object value) {
        request.param(name, value);
        return this;
    }

    public ApiRequest queryParam(String name, Object value) {
        request.queryParam(name, value);
        return this;
    }

    public ApiRequest pathParam(String name, Object value) {
        request.pathParam(name, value);
        return this;
    }

    public ApiRequest header(String name, Object value) {
        request.header(name, value);
        return this;
    }

    public ApiRequest body(Object body) {
        request.body(body);
        return this;
    }

    public ApiResponse get(String path, Object... pathParams) {
        return new ApiResponse(
                request.get(path, pathParams)
        );
    }

    public ApiResponse post(String path, Object... pathParams) {
        return new ApiResponse(
                request.post(path, pathParams)
        );
    }

    public ApiResponse put(String path, Object... pathParams) {
        return new ApiResponse(
                request.put(path, pathParams)
        );
    }

    public ApiResponse patch(String path, Object... pathParams) {
        return new ApiResponse(
                request.patch(path, pathParams)
        );
    }

    public ApiResponse delete(String path, Object... pathParams) {
        return new ApiResponse(
                request.delete(path, pathParams)
        );
    }
}
