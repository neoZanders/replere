package io.github.neoZanders.replere.feature.auth.security;

import java.util.Base64;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.oauth2.core.DelegatingOAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.OAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2TokenValidatorResult;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.*;

@Configuration
public class JwtConfiguration {

  @Bean
  SecretKey jwtSecretKey(
      io.github.neoZanders.replere.feature.auth.security.JwtProperties properties) {
    byte[] secret = Base64.getDecoder().decode(properties.secret());

    if (secret.length < 32) {
      throw new IllegalStateException("JWT secret must contain at least 256 bits");
    }

    return new SecretKeySpec(secret, "HmacSHA256");
  }

  @Bean
  JwtEncoder jwtEncoder(SecretKey secretKey) {
    return NimbusJwtEncoder.withSecretKey(secretKey).algorithm(MacAlgorithm.HS256).build();
  }

  @Bean
  JwtDecoder jwtDecoder(
      SecretKey secretKey,
      io.github.neoZanders.replere.feature.auth.security.JwtProperties properties) {
    NimbusJwtDecoder decoder =
        NimbusJwtDecoder.withSecretKey(secretKey).macAlgorithm(MacAlgorithm.HS256).build();

    OAuth2TokenValidator<Jwt> issuerValidator =
        JwtValidators.createDefaultWithIssuer(properties.issuer());

    OAuth2TokenValidator<Jwt> audienceValidator =
        jwt -> {
          if (jwt.getAudience().contains(properties.audience())) {
            return OAuth2TokenValidatorResult.success();
          }

          return OAuth2TokenValidatorResult.failure(
              new OAuth2Error("invalid_token", "Required audience is missing", null));
        };

    decoder.setJwtValidator(
        new DelegatingOAuth2TokenValidator<>(issuerValidator, audienceValidator));

    return decoder;
  }
}
