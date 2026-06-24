package tests;

/*
  Task

  Step 1 — Login
  - Send a POST request to /auth/login with the credentials as JSON body
  - Extract the accessToken from the response

  Step 2 — Fetch Auth-Protected Cart
  - Use the token as Authorization: Bearer <token> header
  - Send a GET request to /auth/carts/user/1
  - This endpoint returns carts belonging to user 1

  Step 3 — Validate
  - Status code is 200
  - carts array is not empty
  - Every cart belongs to userId = 1
  - Every cart has at least 1 product
  - Every product has price > 0
 */

import com.api.automation.client.CartClient;
import com.api.automation.client.LoginClient;
import com.api.automation.model.cart.CartResponse;
import com.api.automation.model.login.LoginRequest;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;
import validator.CartValidator;

public class AuthCartTest {

    private String accessToken;
    private CartClient cartClient;
    private LoginClient loginClient;
    private CartValidator cartValidator;

    @BeforeClass
    public void setUp() {
        cartClient = new CartClient();
        loginClient = new LoginClient();
        cartValidator = new CartValidator();

        LoginRequest loginRequest = LoginRequest.builder()
                .username("emilys")
                .password("emilyspass")
                .build();
        accessToken = loginClient.login(loginRequest).getAccessToken();
    }

    @Test(description = "Login and then get cart by user id")
    public void validateAuthCartByUserId() {
        CartResponse cartResponse = cartClient.getAuthCartByUserId("1", accessToken);
        cartValidator.validate(cartResponse);
    }
}
