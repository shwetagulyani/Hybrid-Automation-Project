package com.api.automation.client;

import com.api.automation.model.cart.CartResponse;
import com.api.automation.Constants.EndPoint;
import core.framework.core.config.RequestSpecFactory;

import static io.restassured.RestAssured.given;

public class CartClient {

    public CartResponse getAuthCartByUserId(String userId, String token) {
        return given()
                .spec(RequestSpecFactory.getDefaultSpec())
                .header("Authorization", "Bearer " + token)
                .pathParam("userId", userId)
                .when()
                .get(EndPoint.GET_CART_BY_USER.getPath())
                .then()
                .statusCode(200)
                .extract()
                .as(CartResponse.class);
    }
}