package io.github.neoZanders.stockit.feature.auth.refreshtoken;

import io.github.neoZanders.stockit.feature.user.domain.User;

public record IssuedRefreshToken(User user, String value) {}
