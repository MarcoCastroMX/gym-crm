package org.marco.user.service;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.marco.exception.EntityNotFoundException;
import org.marco.exception.TooManyAttemptsException;
import org.marco.revokedToken.service.RevokedTokenService;
import org.marco.tools.BruteForceProtectionService;
import org.marco.user.dto.CreatedUser;
import org.marco.user.model.User;
import org.marco.user.repository.JpaUserDao;
import org.marco.tools.PasswordGenerator;
import org.marco.tools.UsernameGenerator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.security.web.authentication.logout.SecurityContextLogoutHandler;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;
import java.util.Date;
import java.util.Optional;
import java.util.UUID;

@Service
public class UserService {
    private JpaUserDao userDao;
    private UsernameGenerator usernameGenerator;
    private PasswordGenerator passwordGenerator;
    private PasswordEncoder passwordEncoder;
    private AuthenticationManager authenticationManager;
    private JwtEncoder jwtEncoder;
    private RevokedTokenService revokedTokenService;
    private BruteForceProtectionService bruteForceProtectionService;

    private static final Logger LOGGER = LogManager.getLogger();

    public CreatedUser createUser(String firstName, String lastName){
        String username = usernameGenerator.generateValidUsername(firstName,lastName);
        String password = passwordGenerator.generatePassword();

        User user = new User(firstName,lastName,username,passwordEncoder.encode(password));
        userDao.save(user);
        LOGGER.info("User created successfully with id: {}", user.getId());
        return new CreatedUser(user,password);
    }

    @Transactional
    public User changeUserPassword(String username, String newPassword){
        Optional<User> optionalUser = userDao.findByUsername(username);
        if(optionalUser.isEmpty()){
            throw new EntityNotFoundException("User");
        }

        User user = optionalUser.get();
        user.setPassword(passwordEncoder.encode(newPassword));
        return user;
    }

    public String login(String username, String password){
        if(bruteForceProtectionService.isBlocked(username)){
            throw new TooManyAttemptsException("You have been temporarily locked due to too many failed login attempts");
        }

        Authentication authentication;
        try{
            authentication = authenticationManager.authenticate(
                    UsernamePasswordAuthenticationToken.unauthenticated(username,password));
        } catch (BadCredentialsException e) {
            bruteForceProtectionService.loginFailed(username);
            throw e;
        }

        bruteForceProtectionService.loginSucceeded(username);

        String user = authentication.getName();
        Instant now = Instant.now();

        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer("gym-crm")
                .subject(user)
                .issuedAt(now)
                .expiresAt(now.plus(Duration.ofHours(1)))
                .id(UUID.randomUUID().toString())
                .build();

        JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build();

        return jwtEncoder.encode(JwtEncoderParameters.from(header,claims)).getTokenValue();
    }

    @Transactional
    public void logout(Jwt jwt, HttpServletRequest request, HttpServletResponse response) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication != null && authentication.isAuthenticated()) {
            new SecurityContextLogoutHandler().logout(request, response, authentication);

            revokedTokenService.revokedToken(jwt.getId(), Date.from(jwt.getExpiresAt()));
        } else {
            throw new IllegalStateException("Logout requires an authenticated security context");
        }
    }

    @Autowired
    public void setUserDao(JpaUserDao userDao){
        this.userDao = userDao;
    }

    @Autowired
    public void setUsernameGenerator(UsernameGenerator usernameGenerator){
        this.usernameGenerator = usernameGenerator;
    }

    @Autowired
    public void setPasswordGenerator(PasswordGenerator passwordGenerator){
        this.passwordGenerator = passwordGenerator;
    }

    @Autowired
    public void setPasswordEncoder(PasswordEncoder passwordEncoder){
        this.passwordEncoder = passwordEncoder;
    }

    @Autowired
    public void setAuthenticationManager(AuthenticationManager authenticationManager){
        this.authenticationManager = authenticationManager;
    }

    @Autowired
    public void setJwtEncoder(JwtEncoder jwtEncoder){
        this.jwtEncoder = jwtEncoder;
    }

    @Autowired
    public void setRevokedTokenService(RevokedTokenService revokedTokenService){
        this.revokedTokenService = revokedTokenService;
    }

    @Autowired
    public void setBruteForceProtectionService(BruteForceProtectionService bruteForceProtectionService){
        this.bruteForceProtectionService = bruteForceProtectionService;
    }
}
