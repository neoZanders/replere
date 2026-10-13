package io.github.neoZanders.stockit.integrationtest.fixture;

import io.github.neoZanders.stockit.feature.user.domain.User;
import io.github.neoZanders.stockit.feature.user.persistence.UserRepository;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class UserFixture {

  public static final String DEFAULT_PASSWORD = "Password123!";

  private final UserRepository userRepository;
  private final PasswordEncoder passwordEncoder;

  public User create() {
    return create(randomEmail(), DEFAULT_PASSWORD);
  }

  public User create(String email) {
    return create(email, DEFAULT_PASSWORD);
  }

  public User create(String email, String password) {

    User user = User.of(email, passwordEncoder.encode(password));

    return userRepository.saveAndFlush(user);
  }

  private String randomEmail() {
    return "user-" + UUID.randomUUID() + "@example.com";
  }
}
