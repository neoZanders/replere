package io.github.neoZanders.replere.integrationtest.util;

import io.restassured.response.Response;

public class ApiResponse {

  private final Response response;

  public ApiResponse(Response response) {
    this.response = response;
  }

  public io.github.neoZanders.replere.integrationtest.util.ApiResponseAssertions then() {
    return new io.github.neoZanders.replere.integrationtest.util.ApiResponseAssertions(
        response.then());
  }

  public Response raw() {
    return response;
  }
}
