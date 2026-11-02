package io.github.neoZanders.replere.feature.auth.refreshtoken;

import io.github.neoZanders.replere.feature.user.domain.User;

public record IssuedRefreshToken(User user, String value) {}
