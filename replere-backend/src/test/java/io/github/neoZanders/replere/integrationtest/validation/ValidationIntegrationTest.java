package io.github.neoZanders.replere.integrationtest.validation;

import static org.hamcrest.Matchers.*;

import io.github.neoZanders.replere.feature.auth.api.request.LoginRequest;
import io.github.neoZanders.replere.feature.auth.api.request.RefreshTokenRequest;
import io.github.neoZanders.replere.feature.auth.api.request.RegisterRequest;
import io.github.neoZanders.replere.integrationtest.IntegrationTestBase;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

class ValidationIntegrationTest extends IntegrationTestBase {

    private static final String REGISTER_ENDPOINT = "/auth/register";
    private static final String LOGIN_ENDPOINT = "/auth/login";
    private static final String REFRESH_ENDPOINT = "/auth/refresh";

    private static final String VALID_EMAIL = "valid@example.com";
    private static final String VALID_PASSWORD = "Password123!";

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   ", "\t"})
    void testRegister__blankEmail__returnsBadRequest(String email) {
        asGuest()
                .body(new RegisterRequest(email, VALID_PASSWORD))
                .post(REGISTER_ENDPOINT)
                .then()
                .assertBadRequest()
                .body("status", equalTo(400))
                .body("errors[0].code", equalTo("BAD_REQUEST"))
                .body("errors[0].field", equalTo("email"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"not-an-email", "@example.com", "user@"})
    void testRegister__invalidEmailFormat__returnsBadRequest(String email) {
        asGuest()
                .body(new RegisterRequest(email, VALID_PASSWORD))
                .post(REGISTER_ENDPOINT)
                .then()
                .assertBadRequest()
                .body("errors[0].code", equalTo("BAD_REQUEST"))
                .body("errors[0].field", equalTo("email"));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   ", "\t"})
    void testRegister__blankPassword__returnsBadRequest(String password) {
        asGuest()
                .body(new RegisterRequest(VALID_EMAIL, password))
                .post(REGISTER_ENDPOINT)
                .then()
                .assertBadRequest()
                .body("errors[0].code", equalTo("BAD_REQUEST"))
                .body("errors[0].field", equalTo("password"));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   ", "\t"})
    void testLogin__blankPassword__returnsBadRequest(String password) {
        asGuest()
                .body(new LoginRequest(VALID_EMAIL, password))
                .post(LOGIN_ENDPOINT)
                .then()
                .assertBadRequest()
                .body("errors[0].code", equalTo("BAD_REQUEST"))
                .body("errors[0].field", equalTo("password"));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   ", "\t"})
    void testRefresh__blankToken__returnsBadRequest(String token) {
        asGuest()
                .body(new RefreshTokenRequest(token))
                .post(REFRESH_ENDPOINT)
                .then()
                .assertBadRequest()
                .body("errors[0].code", equalTo("BAD_REQUEST"))
                .body("errors[0].field", equalTo("refreshToken"));
    }
}
