package com.api.automation.client;

import com.api.automation.Constants.EndPoint;
import com.api.automation.model.user.CreateUserRequest;
import core.framework.core.config.RequestSpecFactory;
import io.restassured.response.Response;

import static io.restassured.RestAssured.given;

public class UserClient {

    public Response createUser(CreateUserRequest createUserRequest){
        return given()
                .spec(RequestSpecFactory.getDefaultSpec())
                .body(createUserRequest)
                .when()
                .post(EndPoint.ADD_USER.getPath());
    }

    public Response updateUser(CreateUserRequest createUserRequest, int userId){
        return given()
                .spec(RequestSpecFactory.getDefaultSpec())
                .body(createUserRequest)
                .pathParam("id", userId)
                .when()
                .put(EndPoint.USER_BY_ID.getPath());
    }

    public Response getUser(int userId){
        return given()
                .spec(RequestSpecFactory.getDefaultSpec())
                .pathParam("id", userId)
                .when()
                .get(EndPoint.USER_BY_ID.getPath());
    }

    public Response deleteUser( int userId){
        return given()
                .spec(RequestSpecFactory.getDefaultSpec())
                .pathParam("id", userId)
                .when()
                .delete(EndPoint.USER_BY_ID.getPath());
    }


}
