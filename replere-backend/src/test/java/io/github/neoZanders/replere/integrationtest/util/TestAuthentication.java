package io.github.neoZanders.replere.integrationtest.util;

import io.github.neoZanders.replere.feature.auth.security.AccessTokenService;
import io.github.neoZanders.replere.feature.user.domain.User;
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
