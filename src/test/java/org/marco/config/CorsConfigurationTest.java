package org.marco.config;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.http.HttpHeaders;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.web.filter.CorsFilter;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

class CorsConfigurationTest {

    private static final String FRONTEND_ORIGIN = "http://localhost:3000";

    private CorsFilter filter;

    @BeforeEach
    void setUp() {
        filter = filterFor(List.of(FRONTEND_ORIGIN));
    }

    @Test
    void preflight_withAllowedOriginMethodAndHeaders_returnsCorsHeaders() throws Exception {
        var request = preflight("/trainees/Ana.Lopez", FRONTEND_ORIGIN, "PATCH");
        request.addHeader(HttpHeaders.ACCESS_CONTROL_REQUEST_HEADERS, "Authorization, Content-Type");
        var response = new MockHttpServletResponse();
        var chain = new MockFilterChain();

        filter.doFilter(request, response, chain);

        assertEquals(200, response.getStatus());
        assertEquals(FRONTEND_ORIGIN, response.getHeader(HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN));
        assertEquals("GET,POST,PUT,PATCH,DELETE", response.getHeader(HttpHeaders.ACCESS_CONTROL_ALLOW_METHODS));
        assertEquals("Authorization, Content-Type", response.getHeader(HttpHeaders.ACCESS_CONTROL_ALLOW_HEADERS));
        assertNull(response.getHeader(HttpHeaders.ACCESS_CONTROL_ALLOW_CREDENTIALS));
        assertNull(chain.getRequest());
    }

    @Test
    void preflight_withUnlistedOrigin_isForbidden() throws Exception {
        assertForbidden(filter, preflight("/types", "https://other.example", "GET"));
    }

    @Test
    void preflight_withDisallowedMethod_isForbidden() throws Exception {
        assertForbidden(filter, preflight("/types", FRONTEND_ORIGIN, "TRACE"));
    }

    @Test
    void preflight_withDisallowedHeader_isForbidden() throws Exception {
        var request = preflight("/types", FRONTEND_ORIGIN, "GET");
        request.addHeader(HttpHeaders.ACCESS_CONTROL_REQUEST_HEADERS, "X-Unsupported-Header");

        assertForbidden(filter, request);
    }

    @Test
    void preflight_withoutConfiguredOrigins_isForbidden() throws Exception {
        assertForbidden(filterFor(List.of()), preflight("/types", FRONTEND_ORIGIN, "GET"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"/actuator/health", "/docs/index.html", "/webjars/swagger-ui/swagger-ui.css"})
    void preflight_forNonApiPaths_doesNotAllowCrossOriginAccess(String path) throws Exception {
        var response = new MockHttpServletResponse();
        var chain = new MockFilterChain();

        filter.doFilter(preflight(path, FRONTEND_ORIGIN, "GET"), response, chain);

        assertNull(response.getHeader(HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN));
        assertNull(chain.getRequest());
    }

    @Test
    void request_withAllowedOrigin_exposesLocationAndContinuesTheChain() throws Exception {
        var request = new MockHttpServletRequest("POST", "/trainees");
        request.addHeader(HttpHeaders.ORIGIN, FRONTEND_ORIGIN);
        var response = new MockHttpServletResponse();
        var chain = new MockFilterChain();

        filter.doFilter(request, response, chain);

        assertEquals(FRONTEND_ORIGIN, response.getHeader(HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN));
        assertEquals(HttpHeaders.LOCATION, response.getHeader(HttpHeaders.ACCESS_CONTROL_EXPOSE_HEADERS));
        assertSame(request, chain.getRequest());
    }

    @Test
    void configuration_rejectsWildcardOrigin() {
        assertThrows(IllegalArgumentException.class, () -> filterFor(List.of("*")));
    }

    private static CorsFilter filterFor(List<String> origins) {
        return new CorsFilter(new SecurityConfig().corsConfigurationSource(origins));
    }

    private static MockHttpServletRequest preflight(String path, String origin, String method) {
        var request = new MockHttpServletRequest("OPTIONS", path);
        request.addHeader(HttpHeaders.ORIGIN, origin);
        request.addHeader(HttpHeaders.ACCESS_CONTROL_REQUEST_METHOD, method);
        return request;
    }

    private static void assertForbidden(CorsFilter filter, MockHttpServletRequest request) throws Exception {
        var response = new MockHttpServletResponse();
        var chain = new MockFilterChain();

        filter.doFilter(request, response, chain);

        assertEquals(403, response.getStatus());
        assertNull(response.getHeader(HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN));
        assertNull(chain.getRequest());
    }
}
