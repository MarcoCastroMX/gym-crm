package org.marco.logging;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.apache.logging.log4j.CloseableThreadContext;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.UUID;

@Component
public class TransactionLoggingFilter extends OncePerRequestFilter {

    private static final Logger LOGGER = LogManager.getLogger(TransactionLoggingFilter.class);

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {

        try(CloseableThreadContext.Instance id = CloseableThreadContext
                .put("transactionId", UUID.randomUUID().toString())){

            filterChain.doFilter(request,response);
            Object errorDetail = request.getAttribute("errorDetail");

            if (errorDetail != null) {
                LOGGER.info("{} {} -> {} | {}", request.getMethod(), request.getRequestURI(),
                        response.getStatus(), errorDetail);
            } else {
                LOGGER.info("{} {} -> {}", request.getMethod(), request.getRequestURI(),
                        response.getStatus());
            }
        }
    }
}
