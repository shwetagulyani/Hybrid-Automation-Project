package tests;

/* Task 2 — CRUD Flow Validation

  API Base URL: https://dummyjson.com

  ---
  Task

  Step 1 — Create User (POST)
  - Send POST to /users/add with a new user body
  - Validate status 201
  - Extract and store the id from response

  Step 2 — Fetch User (GET)
  - Send GET to /users/{id} using the id from Step 1
  - Validate status 200
  - Validate the fields match what you sent in POST

  Step 3 — Update User (PUT)
  - Send PUT to /users/{id}
  - Update firstName and email
  - Validate status 200
  - Validate the updated fields in response

  Step 4 — Delete User (DELETE)
  - Send DELETE to /users/{id}
  - Validate status 200
  - Validate isDeleted = true in response

    Request Body for POST

  {
    "firstName": "Shweta",
    "lastName": "Gulyani",
    "age": 28,
    "email": "shweta@test.com",
    "username": "shwetag"
  }
  */


import com.api.automation.client.UserClient;
import com.api.automation.model.user.CreateUserRequest;
import com.api.automation.model.user.CreateUserResponse;
import io.restassured.response.Response;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;
import validator.UserValidator;

public class UserCrudTest {
    UserClient userClient = new UserClient();
    UserValidator userValidator = new UserValidator();
    int userId = 1;

    @BeforeClass
    public void setUp() {
        userClient = new UserClient();
        userValidator = new UserValidator();
        userId = 1;  // real existing user
    }

    @Test(description = "test user creation")
    public void validateUserCreation(){
        CreateUserRequest createUserRequest = CreateUserRequest.builder()
                .firstName("Raghu")
                .lastName("Verma")
                .age(23)
                .build();

        Response response = userClient.createUser(createUserRequest);
        userValidator.validateStausCode(response, 201);
        CreateUserResponse userResponse = response.as(CreateUserResponse.class);

    }

    @Test(description = "get user", dependsOnMethods = "validateUserCreation")
    public void validateGetUser(){

        Response response = userClient.getUser(userId);
        userValidator.validateStausCode(response, 200);
        CreateUserResponse userResponse = response.as(CreateUserResponse.class);
        int actualUserId = userResponse.getId();
        userValidator.validateUserId(userResponse, userId);



    }

    @Test(description = "update user", dependsOnMethods = "validateGetUser")
    public void validateUserUpdate(){
        CreateUserRequest createUserRequest = CreateUserRequest.builder()
                .lastName("Kumar")
                .build();

        Response response = userClient.updateUser(createUserRequest,userId );
        userValidator.validateStausCode(response, 200);
        CreateUserResponse userResponse = response.as(CreateUserResponse.class);
        userValidator.validateUserLastName(userResponse, "Kumar");

    }

    @Test(description = "delete user", dependsOnMethods = "validateUserUpdate")
    public void validateUserDeletion(){


        Response response = userClient.deleteUser(userId );
        userValidator.validateStausCode(response, 200);
        CreateUserResponse userResponse = response.as(CreateUserResponse.class);
        userValidator.validateUserDeleted(userResponse);



    }
}
