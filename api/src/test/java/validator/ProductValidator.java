package validator;

import com.api.automation.model.Product;
import com.api.automation.model.ProductResponse;
import io.restassured.response.Response;
import org.testng.Assert;

import java.util.List;

public class ProductValidator {

    public void validateStatusCode(Response response, int expectedCode) {
        Assert.assertEquals(response.getStatusCode(), expectedCode,
                "Expected status code " + expectedCode + " but got " + response.getStatusCode());
    }

    public void validateProduct(Product product) {
        Assert.assertNotNull(product, "Product should not be null");
        Assert.assertTrue(product.getId() > 0, "Product id should be positive");
        Assert.assertNotNull(product.getTitle(), "Product title should not be null");
        Assert.assertFalse(product.getTitle().isBlank(), "Product title should not be blank");
        Assert.assertTrue(product.getPrice() > 0, "Product price should be greater than 0");
        Assert.assertNotNull(product.getCategory(), "Product category should not be null");
        Assert.assertTrue(product.getStock() >= 0, "Product stock should not be negative");
        Assert.assertTrue(product.getDiscountPercentage() >= 0, "Discount percentage should not be negative");
        Assert.assertTrue(product.getRating() >= 0 && product.getRating() <= 5, "Rating should be between 0 and 5");
        Assert.assertNotNull(product.getThumbnail(), "Product thumbnail should not be null");
    }

    public void validateProductList(List<Product> products) {
        Assert.assertNotNull(products, "Product list should not be null");
        Assert.assertFalse(products.isEmpty(), "Product list should not be empty");
        products.forEach(this::validateProduct);
    }

    public void validateProductCategory(Product product, String expectedCategory) {
        Assert.assertEquals(product.getCategory(), expectedCategory,
                "Expected category '" + expectedCategory + "' but got '" + product.getCategory() + "'");
    }

    public void validateProductPrice(Product product, double minPrice, double maxPrice) {
        Assert.assertTrue(product.getPrice() >= minPrice && product.getPrice() <= maxPrice,
                "Price " + product.getPrice() + " is not within range [" + minPrice + ", " + maxPrice + "]");
    }

    public void validateContentType(Response response, String expectedContentType) {
        Assert.assertTrue(response.getContentType().contains(expectedContentType),
                "Expected content type '" + expectedContentType + "' but got '" + response.getContentType() + "'");
    }

    public void validateFirstMedianLastProduct(ProductResponse response, String category){
        List<Product> products = response.getProducts();
        int size = products.size();

        Product first = products.getFirst();
        Product last = products.getLast();
        Product median = products.get(size/2);

        Assert.assertEquals(first.getCategory(), category, "First product category mismatch");
        Assert.assertEquals(median.getCategory(), category, "Median product category mismatch");
        Assert.assertEquals(last.getCategory(), category, "Last product category mismatch");



    }

    public void validatePage(Response response, String category, int expectedStatusCode){
        validateStatusCode(response, expectedStatusCode);
        ProductResponse productResponse = response.as(ProductResponse.class);
        validateFirstMedianLastProduct(productResponse, category);
    }
}