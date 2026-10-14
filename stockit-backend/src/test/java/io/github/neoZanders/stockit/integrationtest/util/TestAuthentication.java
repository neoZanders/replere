package io.github.neoZanders.stockit.integrationtest.util;

import io.github.neoZanders.stockit.feature.auth.security.AccessTokenService;
import io.github.neoZanders.stockit.feature.user.domain.User;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class TestAuthentication {

  private final AccessTokenService accessTokenService;

  public String authorizationHeaderFor(User user) {
    return "Bearer " + accessTokenService.issue(user);
  }
}
