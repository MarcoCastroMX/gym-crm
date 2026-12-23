package org.marco.logging;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.apache.logging.log4j.CloseableThreadContext;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.ThreadContext;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.servlet.HandlerMapping;

import java.io.IOException;
import java.util.List;
import java.util.UUID;
import java.util.regex.Pattern;

@Component
public class TransactionLoggingFilter extends OncePerRequestFilter {

    private static final Logger LOGGER = LogManager.getLogger(TransactionLoggingFilter.class);

    private static final String AUTHENTICATION_FAILURE = "authenticationFailure";

    private static final List<String> API_ROUTES = List.of(
            "/login", "/logout", "/types", "/trainings", "/users/me/password",
            "/trainees", "/trainees/{username}", "/trainees/{username}/available-trainers",
            "/trainees/{username}/trainers", "/trainees/{username}/trainings",
            "/trainers", "/trainers/{username}", "/trainers/{username}/trainings"
    );

    private static final List<Pattern> API_ROUTE_PATTERNS = API_ROUTES.stream()
            .map(route -> Pattern.compile(route.replace("{username}", "[^/]+")))
            .toList();

    public static void markJwtRevoked() {
        if (ThreadContext.containsKey(AUTHENTICATION_FAILURE)) {
            ThreadContext.put(AUTHENTICATION_FAILURE, "JWT_REVOKED");
        }
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {

        try (var context = CloseableThreadContext.put("transactionId", UUID.randomUUID().toString())
                .put(AUTHENTICATION_FAILURE, "UNAUTHORIZED")) {

            filterChain.doFilter(request, response);

            int status = response.getStatus();
            String route = routeForLog(request);

            if (status == HttpServletResponse.SC_UNAUTHORIZED) {
                LOGGER.info("method={} route={} status={} reason={}", request.getMethod(), route, status,
                        ThreadContext.get(AUTHENTICATION_FAILURE));
            } else if (status == HttpServletResponse.SC_FORBIDDEN) {
                LOGGER.info("method={} route={} status={} reason=FORBIDDEN", request.getMethod(), route, status);
            } else {
                LOGGER.info("method={} route={} status={}", request.getMethod(), route, status);
            }
        }
    }

    private String routeForLog(HttpServletRequest request) {
        Object pattern = request.getAttribute(HandlerMapping.BEST_MATCHING_PATTERN_ATTRIBUTE);
        if (pattern != null) {
            return pattern.toString();
        }

        String path = request.getRequestURI().substring(request.getContextPath().length());
        for (int i = 0; i < API_ROUTES.size(); i++) {
            if (API_ROUTE_PATTERNS.get(i).matcher(path).matches()) {
                return API_ROUTES.get(i);
            }
        }
        return "[unmatched]";
    }
}
