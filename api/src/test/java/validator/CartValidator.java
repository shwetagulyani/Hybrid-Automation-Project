package validator;

import com.api.automation.model.cart.Cart;
import com.api.automation.model.cart.CartResponse;
import com.api.automation.model.cart.Product;
import io.restassured.response.Response;
import org.testng.Assert;

public class CartValidator {

    public void validate(CartResponse response) {
        validateCartNotEmpty(response);
        validateAllCartsUserId(response, 1);
        validateAllCartsHaveProducts(response);
        validateAllProductPricesGreaterThanZero(response);
    }

    public void validateStatusCode(Response response, int expectedStatusCode) {
        Assert.assertEquals(response.statusCode(), expectedStatusCode,
                "Status doesn't match, actual: " + response.getStatusCode());
    }

    public void validateCartNotEmpty(CartResponse response) {
        Assert.assertNotNull(response.getCarts(), "Carts list is null");
        Assert.assertFalse(response.getCarts().isEmpty(), "Carts list is empty");
    }

    public void validateAllCartsUserId(CartResponse response, int expectedUserId) {
        for (Cart cart : response.getCarts()) {
            Assert.assertEquals(cart.getUserId(), expectedUserId,
                    "Cart id=" + cart.getId() + " has wrong userId, actual: " + cart.getUserId());
        }
    }

    public void validateAllCartsHaveProducts(CartResponse response) {
        for (Cart cart : response.getCarts()) {
            Assert.assertNotNull(cart.getProducts(),
                    "Cart id=" + cart.getId() + " has null products");
            Assert.assertFalse(cart.getProducts().isEmpty(),
                    "Cart id=" + cart.getId() + " has no products");
        }
    }

    public void validateAllProductPricesGreaterThanZero(CartResponse response) {
        for (Cart cart : response.getCarts()) {
            for (Product product : cart.getProducts()) {
                Assert.assertTrue(product.getPrice() > 0,
                        "Cart id=" + cart.getId() + ", product id=" + product.getId()
                        + " has invalid price: " + product.getPrice());
            }
        }
    }



    public void validateCartTotal(CartResponse response) {
        for (Cart cart : response.getCarts()) {
            double expectedTotal = 0;
            for (Product product : cart.getProducts()) {
                expectedTotal += product.getTotal();
            }
            Assert.assertEquals(cart.getTotal(), expectedTotal, 0.01,
                    "Cart id=" + cart.getId() + " total mismatch. Expected: "
                            + expectedTotal + " actual: " + cart.getTotal());
        }
    }


}