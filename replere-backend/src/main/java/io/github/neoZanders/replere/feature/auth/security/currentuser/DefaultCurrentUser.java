package io.github.neoZanders.replere.feature.auth.security.currentuser;

import io.github.neoZanders.replere.feature.user.domain.User;
import io.github.neoZanders.replere.feature.user.persistence.UserRepository;
import java.util.UUID;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
final class DefaultCurrentUser
    implements io.github.neoZanders.replere.feature.auth.security.currentuser.CurrentUser {

  private final UUID userId;

  private final UserRepository userRepository;

  private User user;

  @Override
  public UUID getUserId() {
    return userId;
  }

  @Override
  public User getUser() {
    if (user == null) {
      user =
          userRepository
              .findById(userId)
              .orElseThrow(() -> new IllegalStateException("Authenticated user no longer exists"));
    }
    return user;
  }
}
