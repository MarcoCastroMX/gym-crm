package org.marco.config;

import org.marco.logging.TransactionLoggingFilter;
import org.marco.user.repository.UserDao;
import org.springframework.boot.security.autoconfigure.web.servlet.SecurityFilterProperties;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;
import org.springframework.core.env.Profiles;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.OAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2TokenValidatorResult;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.util.Base64;
import java.util.List;

@Configuration
public class SecurityConfig {

    @Value("${JWT_SECRET_KEY}")
    private String secretKeyString;

    private UserDao userDao;

    @Bean
    public FilterRegistrationBean<TransactionLoggingFilter> transactionLoggingRegistration(
            TransactionLoggingFilter filter, SecurityFilterProperties securityFilterProperties) {
        var registration = new FilterRegistrationBean<>(filter);
        registration.setOrder(securityFilterProperties.getOrder() - 1);
        return registration;
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http, Environment environment,
                                           UrlBasedCorsConfigurationSource corsConfigurationSource) {
        return http
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .cors(cors -> cors.configurationSource(corsConfigurationSource))
                .csrf(AbstractHttpConfigurer::disable)
                .authorizeHttpRequests(auth -> {
                    if (environment.acceptsProfiles(Profiles.of("local"))) {
                        auth.requestMatchers(HttpMethod.GET, "/docs/**", "/webjars/swagger-ui/**").permitAll();
                    }
                    auth.requestMatchers(HttpMethod.POST, "/login", "/trainees", "/trainers").permitAll()
                            .anyRequest().authenticated();
                })
                .oauth2ResourceServer(resourceServer ->
                        resourceServer.jwt(Customizer.withDefaults()))
                .logout(AbstractHttpConfigurer::disable)
                .build();
    }

    @Bean
    public UrlBasedCorsConfigurationSource corsConfigurationSource(
            @Value("${app.cors.allowed-origins}") List<String> allowedOrigins) {
        if (allowedOrigins.contains("*")) {
            throw new IllegalArgumentException("CORS requires explicit allowed origins");
        }

        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOrigins(allowedOrigins);
        configuration.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE"));
        configuration.setAllowedHeaders(List.of(HttpHeaders.AUTHORIZATION, HttpHeaders.CONTENT_TYPE));
        configuration.setExposedHeaders(List.of(HttpHeaders.LOCATION));
        configuration.setAllowCredentials(false);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        for (String path : List.of("/login", "/logout", "/trainees", "/trainees/**",
                "/trainers", "/trainers/**", "/trainings", "/types", "/users/me/password")) {
            source.registerCorsConfiguration(path, configuration);
        }
        return source;
    }

    @Bean
    public AuthenticationManager loginAuthenticationManager(UserDetailsService users, PasswordEncoder passwords){
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider(users);
        provider.setPasswordEncoder(passwords);
        return new ProviderManager(provider);
    }

    @Bean
    public PasswordEncoder passwordEncoder(){
        return new BCryptPasswordEncoder();
    }

    @Bean
    public JwtEncoder jwtEncoder(SecretKey jwtSigningKey){
        return NimbusJwtEncoder.withSecretKey(jwtSigningKey)
                .algorithm(MacAlgorithm.HS256)
                .build();
    }

    @Bean
    public JwtDecoder jwtDecoder(SecretKey jwtSigningKey){
        var decoder = NimbusJwtDecoder.withSecretKey(jwtSigningKey)
                .macAlgorithm(MacAlgorithm.HS256)
                .build();

        OAuth2TokenValidator<Jwt> standardValidator = JwtValidators.createDefaultWithIssuer("gym-crm");
        decoder.setJwtValidator(jwt -> {
            var standardResult = standardValidator.validate(jwt);
            if (standardResult.hasErrors()) {
                return standardResult;
            }

            String username = jwt.getSubject();
            String jti = jwt.getId();
            if (username == null || username.isBlank() || jti == null || jti.isBlank() || jwt.getExpiresAt() == null) {
                return OAuth2TokenValidatorResult.failure(new OAuth2Error("invalid_token"));
            }

            return switch (userDao.findTokenAccess(username, jti)) {
                case ALLOWED -> OAuth2TokenValidatorResult.success();
                case REVOKED -> {
                    TransactionLoggingFilter.markJwtRevoked();
                    yield OAuth2TokenValidatorResult.failure(new OAuth2Error("invalid_token"));
                }
                case ACCOUNT_UNAVAILABLE -> OAuth2TokenValidatorResult.failure(new OAuth2Error("invalid_token"));
            };
        });

        return decoder;
    }

    @Bean
    public SecretKey jwtSecretKey(){
        byte[] decodedKey = Base64.getDecoder().decode(secretKeyString);
        return new SecretKeySpec(decodedKey, "HmacSHA256");
    }

    @Autowired
    public void setUserDao(UserDao userDao){
        this.userDao = userDao;
    }

}
