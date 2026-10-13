package io.github.neoZanders.stockit.feature.auth.security.error;

import io.github.neoZanders.stockit.common.error.Error;
import io.github.neoZanders.stockit.common.web.ErrorMapper;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import tools.jackson.databind.json.JsonMapper;

@Component
@RequiredArgsConstructor
public class SecurityErrorResponseConstructor {

  private final ErrorMapper errorMapper;
  private final JsonMapper jsonMapper;

  public void construct(HttpServletResponse response, Error error) throws IOException {

    ErrorMapper.MappedError mapped = errorMapper.map(List.of(error));

    response.setStatus(mapped.status().value());

    response.setContentType(MediaType.APPLICATION_JSON_VALUE);

    response.setCharacterEncoding(StandardCharsets.UTF_8.name());

    jsonMapper.writeValue(response.getOutputStream(), mapped.response());
  }
}
