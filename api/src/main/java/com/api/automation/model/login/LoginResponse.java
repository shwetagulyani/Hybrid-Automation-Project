package com.api.automation.model.login;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class LoginResponse {
    private String accessToken;
    private String refreshToken;
    private String username;
    private String email;
    private String firstName;
    private String lastName;
}
