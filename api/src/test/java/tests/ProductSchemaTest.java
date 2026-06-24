package tests;

import core.framework.core.config.RequestSpecFactory;
import org.testng.annotations.Test;

import static io.restassured.RestAssured.given;
import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;

public class ProductSchemaTest {

    @Test(description = "Validate product schema")
    public void validateProductSchema() {
        given()
                .spec(RequestSpecFactory.getDefaultSpec())
        .when()
                .get("/products/1")
        .then()
                .statusCode(200)
                .body(matchesJsonSchemaInClasspath("schemas/product-schema.json"));
    }
}