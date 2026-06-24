package validator;

import com.api.automation.model.user.CreateUserResponse;
import io.restassured.response.Response;
import org.testng.Assert;

public class UserValidator {

    public void validateStausCode(Response response, int expectedStatusCode){
        Assert.assertEquals(response.getStatusCode(), expectedStatusCode, "Status doesn't match");
    }

    public void validateUserLastName(CreateUserResponse userResponse, String lastname){
        Assert.assertEquals(userResponse.getLastName(), lastname);
    }

    public void validateUserId(CreateUserResponse userResponse, int id){
        Assert.assertEquals(userResponse.getId(), id);
    }

    public void validateUserDeleted(CreateUserResponse userResponse){
        Assert.assertTrue(userResponse.getIsDeleted());
    }


}
