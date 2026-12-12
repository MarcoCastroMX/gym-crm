package org.marco.auth;

import org.marco.user.dto.LoginCredentials;
import org.springframework.stereotype.Component;

import java.util.Base64;

@Component
public class AuthorizationExtractor {

    public LoginCredentials extractAuthorization(String header){
        if(header.isBlank()){
            throw new RuntimeException("Authorization Header is empty");
        }

        if(!header.contains("Basic ") || header.contains("basic ")){
            throw new RuntimeException(("Wrong Authorization header format"));
        }
        String value = header.substring(6);
        byte[] decodedBytes;
        try{
            decodedBytes = Base64.getDecoder().decode(value);
        }catch (IllegalArgumentException e){
            throw new RuntimeException("Unable to decode");
        }

        String decodedString = new String(decodedBytes);
        if(!decodedString.contains(":")){
            throw new RuntimeException("Key does not contains the correct forma <username>:<password> ");
        }

        String[] splitString = decodedString.split(":",2);

        if(splitString[0].isBlank()){
            throw new RuntimeException("Username is blank");
        }
        if(splitString[1].isBlank()){
            throw new RuntimeException("Password is blank");
        }

        return new LoginCredentials(splitString[0],splitString[1]);
    }

}
