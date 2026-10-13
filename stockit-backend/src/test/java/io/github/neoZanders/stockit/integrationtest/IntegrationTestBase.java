package io.github.neoZanders.stockit.integrationtest;

import io.github.neoZanders.stockit.integrationtest.config.IntegrationTestConfiguration;
import io.github.neoZanders.stockit.integrationtest.util.ApiRequest;
import io.github.neoZanders.stockit.integrationtest.util.DatabaseCleaner;
import io.github.neoZanders.stockit.integrationtest.util.TestAuthentication;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest(
        webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT
)
@ActiveProfiles("test")
@Import(IntegrationTestConfiguration.class)
public abstract class IntegrationTestBase {

    @LocalServerPort
    private int port;

    @Autowired
    private DatabaseCleaner databaseCleaner;

    @Autowired
    private TestAuthentication testAuthentication;

    private RequestSpecification baseRequestSpecification;

    @BeforeEach
    void setUpIntegrationTest() {
        databaseCleaner.clean();

        baseRequestSpecification = new RequestSpecBuilder()
                .setBaseUri("http://localhost")
                .setPort(port)
                .setBasePath("/api")
                .setContentType(ContentType.JSON)
                .build();
    }

    protected ApiRequest asUser() {
        return new ApiRequest(
                baseRequestSpecification,
                null // Later: testAuthentication.authorizationHeaderFor(user)
        );
    }

    protected ApiRequest asGuest() {
        return new ApiRequest(baseRequestSpecification, null);
    }
}
