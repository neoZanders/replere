package io.github.neoZanders.replere.feature.auth.security.currentuser;

import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
@RequiredArgsConstructor
public class AuthWebMvcConfiguration implements WebMvcConfigurer {

  private final io.github
          .neoZanders
          .replere
          .feature
          .auth
          .security
          .currentuser
          .CurrentUserArgumentResolver
      currentUserArgumentResolver;

  @Override
  public void addArgumentResolvers(List<HandlerMethodArgumentResolver> resolvers) {
    resolvers.add(currentUserArgumentResolver);
  }
}
