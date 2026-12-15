package org.marco.user.controller;

import org.marco.GymFacade;
import org.marco.auth.AuthenticationService;
import org.marco.auth.AuthorizationExtractor;
import org.marco.exception.AuthenticationException;
import org.marco.user.dto.LoginCredentials;
import org.marco.user.dto.PasswordChangeRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
public class UserController {

    private GymFacade gymFacade;
    private AuthenticationService auth;
    private AuthorizationExtractor authorizationExtractor;

    @GetMapping("/login")
    public ResponseEntity<Void> login(@RequestHeader(name = "Authorization", defaultValue = "") String authorization){
        LoginCredentials credentials = authorizationExtractor.extractAuthorization(authorization);

        if(!auth.authorize(credentials.username(),credentials.password())){
            throw new AuthenticationException();
        }
        return ResponseEntity.ok().build();
    }

    @PutMapping("/users/me/password")
    public ResponseEntity<Void> changePassword(
            @RequestHeader(name = "Authorization", defaultValue = "") String authorization,
            @RequestBody PasswordChangeRequest passwordChangeRequest){

        LoginCredentials credentials = authorizationExtractor.extractAuthorization(authorization);
        gymFacade.changeUserPassword(credentials.username(),credentials.password(),passwordChangeRequest.newPassword());
        return new ResponseEntity<>(HttpStatus.OK);
    }

    @Autowired
    public void setGymFacade(GymFacade gymFacade){
        this.gymFacade = gymFacade;
    }

    @Autowired
    public void setAuthorizationExtractor(AuthorizationExtractor authorizationExtractor){
        this.authorizationExtractor = authorizationExtractor;
    }

    @Autowired
    public void setAuthenticationService(AuthenticationService auth){
        this.auth = auth;
    }

}
