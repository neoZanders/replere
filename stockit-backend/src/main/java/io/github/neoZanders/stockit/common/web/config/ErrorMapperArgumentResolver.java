package io.github.neoZanders.stockit.common.web.config;

import io.github.neoZanders.stockit.common.web.ErrorMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.core.MethodParameter;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.support.WebDataBinderFactory;
import org.springframework.web.context.request.NativeWebRequest;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.method.support.ModelAndViewContainer;

@Component
@RequiredArgsConstructor
public final class ErrorMapperArgumentResolver
        implements HandlerMethodArgumentResolver {

    private final ErrorMapper errorMapper;

    @Override
    public boolean supportsParameter(
            MethodParameter parameter
    ) {
        return parameter
                .getParameterType()
                .equals(ErrorMapper.class);
    }

    @Override
    public Object resolveArgument(
            MethodParameter parameter,
            ModelAndViewContainer mavContainer,
            NativeWebRequest webRequest,
            WebDataBinderFactory binderFactory
    ) {
        return errorMapper;
    }
}