package org.marco.auth;

import org.springframework.core.MethodParameter;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.support.WebDataBinderFactory;
import org.springframework.web.context.request.NativeWebRequest;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.method.support.ModelAndViewContainer;

import java.time.Instant;

public final class JwtTestSupport {
    public static final Instant EXPIRES_AT = Instant.parse("2030-01-01T00:00:00Z");
    public static final String TOKEN_ID = "test-token-id";

    private JwtTestSupport() {
    }

    public static Jwt jwt(String username) {
        return Jwt.withTokenValue("test-token")
                .header("alg", "HS256")
                .subject(username)
                .jti(TOKEN_ID)
                .expiresAt(EXPIRES_AT)
                .build();
    }

    public static HandlerMethodArgumentResolver principal(Jwt jwt) {
        return new HandlerMethodArgumentResolver() {
            @Override
            public boolean supportsParameter(MethodParameter parameter) {
                return parameter.hasParameterAnnotation(AuthenticationPrincipal.class)
                        && parameter.getParameterType() == Jwt.class;
            }

            @Override
            public Object resolveArgument(MethodParameter parameter, ModelAndViewContainer container,
                                          NativeWebRequest request, WebDataBinderFactory binderFactory) {
                return jwt;
            }
        };
    }
}
