package com.api.automation.client;

import com.api.automation.Constants.EndPoint;
import com.api.automation.model.login.LoginRequest;
import com.api.automation.model.login.LoginResponse;
import core.framework.core.config.RequestSpecFactory;

import static io.restassured.RestAssured.given;

public class LoginClient {

    public LoginResponse login(LoginRequest loginRequest){
        return given()
                .spec(RequestSpecFactory.getDefaultSpec())
                .body(loginRequest)
                .when()
                .post(EndPoint.AUTH_LOGIN.getPath())
                .then()
                .statusCode(200)
                .extract()
                .as(LoginResponse.class);
    }

}
