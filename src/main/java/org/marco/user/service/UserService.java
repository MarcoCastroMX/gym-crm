package org.marco.user.service;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.marco.exception.EntityNotFoundException;
import org.marco.user.dto.CreatedUser;
import org.marco.user.model.User;
import org.marco.user.repository.JpaUserDao;
import org.marco.tools.PasswordGenerator;
import org.marco.tools.UsernameGenerator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;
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
        Authentication authentication = authenticationManager.authenticate(
                UsernamePasswordAuthenticationToken.unauthenticated(username,password));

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
}
