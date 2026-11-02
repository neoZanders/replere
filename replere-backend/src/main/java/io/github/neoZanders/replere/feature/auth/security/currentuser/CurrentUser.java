package io.github.neoZanders.replere.feature.auth.security.currentuser;

import io.github.neoZanders.replere.feature.user.domain.User;
import java.util.UUID;

public interface CurrentUser {

  UUID getUserId();

  User getUser();
}
