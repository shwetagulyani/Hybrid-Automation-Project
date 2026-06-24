package core.framework.core.config;

import io.restassured.builder.RequestSpecBuilder;
import io.restassured.filter.log.RequestLoggingFilter;
import io.restassured.filter.log.ResponseLoggingFilter;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;

public class RequestSpecFactory {

    private static final ConfigManager config = ConfigManager.getInstance();

    private RequestSpecFactory() {}

    public static RequestSpecification getDefaultSpec() {
        return new RequestSpecBuilder()
                .setBaseUri(config.get("api.base.url"))
                .setContentType(ContentType.JSON)
                .addHeader("Accept", ContentType.JSON.getAcceptHeader())
                .setRelaxedHTTPSValidation()
                .addFilter(new RequestLoggingFilter())
                .addFilter(new ResponseLoggingFilter())
                .build();
    }

    public static RequestSpecification getAuthSpec() {
        String token = TokenManager.getInstance().getAccessToken();
        return new RequestSpecBuilder()
                .addRequestSpecification(getDefaultSpec())
                .addHeader("Authorization", "Bearer " + token)
                .build();
    }

    public static RequestSpecification getSpecWithTimeout() {
        return new RequestSpecBuilder()
                .addRequestSpecification(getDefaultSpec())
                .build();
    }
}