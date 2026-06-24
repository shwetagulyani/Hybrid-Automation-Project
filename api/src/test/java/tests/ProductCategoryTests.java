package tests;

import com.api.automation.client.ProductApiClient;
import com.api.automation.model.Category;
import com.api.automation.model.ProductResponse;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;
import validator.ProductValidator;

import java.util.List;
import java.util.Random;

public class ProductCategoryTests {

    private ProductApiClient productApiClient;
    ProductValidator productValidator;
    @BeforeClass
    public void setUp(){
        productApiClient = new ProductApiClient();
        productValidator = new ProductValidator();
    }

    @Test(description = "Test Product By category")
    public void testProductByCategoryPagination(){

        List<Category> categories = productApiClient.getCategories();

        String selectedCategory = categories.get(new Random().nextInt(categories.size())).getSlug();
        System.out.println("Selected category: " + selectedCategory);

        int limit = 5;
        ProductResponse productResponse = productApiClient.getProductByCategory(selectedCategory, 0, limit);
        int total = productResponse.getTotal();

        int pageCount = (int) Math.ceil(total/limit);

        for (int page = 1; page <= pageCount; page++){
            int skip = (page-1)*limit;
            ProductResponse productResponse1 = productApiClient.getProductByCategory(selectedCategory, 0, limit);
            productValidator.validateFirstMedianLastProduct(productResponse1, selectedCategory);



        }

    }





}
