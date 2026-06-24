package com.api.automation.client;


import com.api.automation.Constants.EndPoint;
import com.api.automation.model.Category;
import com.api.automation.model.ProductResponse;
import core.framework.core.config.ConfigManager;
import core.framework.core.config.RequestSpecFactory;
import io.restassured.common.mapper.TypeRef;

import java.util.List;

import static io.restassured.RestAssured.given;

public class ProductApiClient {

    private final ConfigManager configManager = ConfigManager.getInstance();

    public List<Category> getCategories() {
        return given().
                spec(RequestSpecFactory.getDefaultSpec())
                .when()
                .get(EndPoint.CATEGORIES.getPath())
                .as(new TypeRef<List<Category>>() {});
    }

    public ProductResponse getProductByCategory(String category, int skip, int limit){
        return  given()
                .spec(RequestSpecFactory.getDefaultSpec())
                .pathParam("category", category)
                .queryParam("skip", skip)
                .queryParam("limit", limit)
                .when()
                .get(EndPoint.GET_PRODUCT_BY_CATEGORY.getPath())
                .as(ProductResponse.class);
    }

}
