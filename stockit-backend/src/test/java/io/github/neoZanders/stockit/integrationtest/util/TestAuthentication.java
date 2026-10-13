package io.github.neoZanders.stockit.integrationtest.util;

import org.springframework.stereotype.Component;

@Component
public class TestAuthentication {

    public String authorizationHeaderFor() {
        return "Bearer ";
    }
}
