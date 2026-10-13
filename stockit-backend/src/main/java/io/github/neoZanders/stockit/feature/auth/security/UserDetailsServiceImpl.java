package io.github.neoZanders.stockit.feature.auth.security;

import io.github.neoZanders.stockit.feature.user.domain.User;
import io.github.neoZanders.stockit.feature.user.persistence.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserDetailsServiceImpl implements UserDetailsService {

  private final UserRepository userRepository;

  @Override
  public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {

    String normalizedEmail = User.normalizeEmail(email);

    return userRepository
        .findByEmail(normalizedEmail)
        .map(UserPrincipal::from)
        .orElseThrow(() -> new UsernameNotFoundException("User not found"));
  }
}
