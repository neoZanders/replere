package io.github.neoZanders.stockit.feature.auth.security.currentuser;

import io.github.neoZanders.stockit.feature.user.domain.User;
import java.util.UUID;

public interface CurrentUser {

  UUID getUserId();

  User getUser();
}
