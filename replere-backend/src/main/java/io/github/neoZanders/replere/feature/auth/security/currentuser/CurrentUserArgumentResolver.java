package io.github.neoZanders.replere.feature.auth.security.currentuser;

import io.github.neoZanders.replere.feature.user.persistence.UserRepository;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.core.MethodParameter;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.support.WebDataBinderFactory;
import org.springframework.web.context.request.NativeWebRequest;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.method.support.ModelAndViewContainer;

@Component
@RequiredArgsConstructor
public class CurrentUserArgumentResolver implements HandlerMethodArgumentResolver {

  private final UserRepository userRepository;

  @Override
  public boolean supportsParameter(MethodParameter parameter) {
    return parameter
        .getParameterType()
        .equals(io.github.neoZanders.replere.feature.auth.security.currentuser.CurrentUser.class);
  }

  @Override
  public Object resolveArgument(
      MethodParameter parameter,
      ModelAndViewContainer mavContainer,
      NativeWebRequest webRequest,
      WebDataBinderFactory binderFactory) {
    Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

    if (!(authentication instanceof JwtAuthenticationToken jwtAuthentication)) {
      throw new IllegalStateException("CurrentUser requires JWT authentication");
    }

    String subject = jwtAuthentication.getToken().getSubject();

    UUID userId = UUID.fromString(subject);

    return new io.github.neoZanders.replere.feature.auth.security.currentuser.DefaultCurrentUser(
        userId, userRepository);
  }
}
