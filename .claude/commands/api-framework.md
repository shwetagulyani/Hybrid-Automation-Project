# API Automation Framework Guide

Use this skill when: adding a new test case, creating a new API client, debugging build issues, or onboarding new scenarios to the framework.

---

## Project Setup

### Maven Multi-Module Rules
- Parent POM must have `<packaging>pom</packaging>` and NO `src/` folder
- Child POMs must have `<parent>` block pointing to parent
- Never repeat properties in child POMs — they inherit from parent
- All versions managed in parent `<dependencyManagement>`

### Java + Maven Fix (macOS)
If `mvn` uses wrong Java version:
```bash
# Add to ~/.zshrc
export JAVA_HOME=/Users/shwetagulyani/Library/Java/JavaVirtualMachines/corretto-21.0.11/Contents/Home
source ~/.zshrc
```

### Lombok + Maven Fix
Add to parent `pom.xml` — required for Maven to process `@Data`, `@Builder`:
```xml
<build>
  <plugins>
    <plugin>
      <groupId>org.apache.maven.plugins</groupId>
      <artifactId>maven-compiler-plugin</artifactId>
      <version>3.13.0</version>
      <configuration>
        <annotationProcessorPaths>
          <path>
            <groupId>org.projectlombok</groupId>
            <artifactId>lombok</artifactId>
            <version>1.18.34</version>
          </path>
        </annotationProcessorPaths>
      </configuration>
    </plugin>
  </plugins>
</build>
```

---

## How to Add a New Test Case (6 Steps)

### Step 1 — Add endpoint to `EndPoint.java`
```java
GET_USER("/users/{id}"),
ADD_USER("/users/add"),
// {curly} = path param, always use .pathParam() not .queryParam()
```

### Step 2 — Create Request POJO (for POST/PUT)
```java
@Data
@Builder
public class UserRequest {
    private String firstName;
    private String email;
}

// Usage
UserRequest.builder().firstName("Shweta").email("s@test.com").build();
```

### Step 3 — Create Response POJO
```java
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class UserResponse {
    private int id;
    private String firstName;
    private Boolean isDeleted;   // Boolean not boolean — can be null for non-delete calls
    private String deletedOn;
}
```

### Step 4 — Create/Update Client (SRP — return raw Response)
```java
public Response createUser(UserRequest request) {
    return given()
            .spec(RequestSpecFactory.getDefaultSpec())
            .body(request)                        // BEFORE .when()
            .when()
            .post(EndPoint.ADD_USER.getPath())   // request sent here
            // NO statusCode check — validator's job
    ;
}

public Response getUserById(int userId) {
    return given()
            .spec(RequestSpecFactory.getDefaultSpec())
            .pathParam("id", userId)              // matches {id} in path
            .when()
            .get(EndPoint.GET_USER.getPath());
}
```

### Step 5 — Create/Update Validator
```java
public void validate(Response response, int expectedStatus) {
    Assert.assertEquals(response.statusCode(), expectedStatus,
            "Status mismatch, actual: " + response.statusCode());
}

public void validateUser(UserResponse user, String expectedName) {
    Assert.assertNotNull(user.getId(), "ID should not be null");
    Assert.assertEquals(user.getFirstName(), expectedName,
            "Name mismatch, actual: " + user.getFirstName());
}

// For lists — always iterate ALL, never just get(0) or get(1)
public void validateAllProducts(List<Product> products) {
    Assert.assertFalse(products.isEmpty(), "List is empty");
    for (Product p : products) {
        Assert.assertTrue(p.getPrice() > 0, "Price invalid: " + p.getPrice());
    }
}
```

### Step 6 — Write Test
```java
public class UserCrudTest {

    private UserClient userClient;
    private UserValidator userValidator;
    private int userId = 1;  // use existing ID for mock APIs

    @BeforeClass
    public void setUp() {
        userClient = new UserClient();
        userValidator = new UserValidator();
    }

    @Test
    public void createUser() {
        UserRequest request = UserRequest.builder().firstName("Shweta").build();
        Response response = userClient.createUser(request);
        userValidator.validate(response, 201);
    }

    @Test(dependsOnMethods = "createUser")   // exact method name in quotes
    public void getUser() {
        Response response = userClient.getUserById(userId);
        userValidator.validate(response, 200);
    }

    @Test(dependsOnMethods = "getUser")
    public void updateUser() { ... }

    @Test(dependsOnMethods = "updateUser")
    public void deleteUser() { ... }
}
```

---

## Auth Token Flow

### Simple (for single test class)
```java
@BeforeClass
public void setUp() {
    LoginRequest request = LoginRequest.builder()
            .username("emilys")
            .password("emilyspass")
            .build();
    accessToken = loginClient.login(request).getAccessToken();
}

@Test
public void testProtectedEndpoint() {
    given()
        .spec(RequestSpecFactory.getDefaultSpec())
        .header("Authorization", "Bearer " + accessToken)
        .when()
        .get("/auth/carts/user/1");
}
```

### Advanced (long suites, parallel execution)
Use `TokenManager` singleton — auto-login + auto-refresh using JWT `exp` claim.
`RequestSpecFactory.getAuthSpec()` calls `TokenManager` internally.

---

## RestAssured Patterns

### Request phases — order matters
```java
given()              // SETUP: spec, body, headers, params — ALL go here
    .spec(...)
    .body(request)   // must be before .when()
    .pathParam(...)
    .header(...)
.when()              // REQUEST: get/post/put/delete
    .post("/path")
.then()              // VALIDATE + EXTRACT
    .statusCode(200)
    .extract()
    .as(Response.class);
```

### Path param vs Query param
```java
// Path param — replaces {placeholder} in URL
.pathParam("id", 1)          // /users/{id} → /users/1
.pathParam("category", "smartphones")  // /products/{category} → /products/smartphones

// Query param — appended as ?key=value
.queryParam("skip", 0)       // ?skip=0
.queryParam("limit", 5)      // ?skip=0&limit=5
```

### Deserializing response
```java
// Without status check (simple)
.post("/path").as(MyResponse.class);

// With status check (recommended)
.post("/path").then().statusCode(201).extract().as(MyResponse.class);

// For generic types (List)
.get("/path").as(new TypeRef<List<Category>>() {});
```

---

## TestNG Patterns

### Assertion with message — always include message
```java
Assert.assertEquals(actual, expected, "Clear message with actual: " + actual);
Assert.assertTrue(price > 0, "Price should be > 0, actual: " + price);
Assert.assertNotNull(obj, "Object should not be null");
Assert.assertFalse(list.isEmpty(), "List should not be empty");

// Floating point — always use delta
Assert.assertEquals(actualPrice, expectedPrice, 0.01, "Price mismatch");
```

### dependsOnMethods — common mistakes
```java
// Wrong — method reference
@Test(dependsOnMethods = validateUserCreation)

// Wrong — typo in name
@Test(dependsOnMethods = "validateUserCreation")  // but actual is "validateUserCreate"

// Correct — exact method name as String
@Test(dependsOnMethods = "validateUserCreation")
public void validateGetUser() { ... }
```

### CRUD chain
```java
createUser → getUser → updateUser → deleteUser
// each dependsOnMethods = previous method name
```

---

## Schema Validation

### Setup
Add to `api/pom.xml`:
```xml
<dependency>
    <groupId>io.rest-assured</groupId>
    <artifactId>json-schema-validator</artifactId>
    <version>5.4.0</version>
</dependency>
```

Create: `src/test/resources/schemas/product-schema.json`

### Schema structure
```json
{
  "$schema": "http://json-schema.org/draft-07/schema#",
  "type": "object",
  "required": ["id", "title", "price"],
  "properties": {
    "id":    { "type": "integer" },
    "title": { "type": "string" },
    "price": { "type": "number", "minimum": 0 },
    "rating": { "type": "number", "minimum": 0, "maximum": 5 }
  }
}
```

### Usage in test
```java
import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;

.then()
.statusCode(200)
.body(matchesJsonSchemaInClasspath("schemas/product-schema.json"));
```

---

## Common Bugs Reference

| Bug | Fix |
|---|---|
| `queryParam` for `{path}` param | Use `pathParam("key", val)` |
| `assertTrue(stringValue, msg)` | Use `assertEquals(actual, expected, msg)` |
| Validate only `get(0)` or `get(1)` | Iterate ALL with for-each loop |
| `Math.ceil(int/int)` always wrong | Cast first: `(double) total / limit` |
| `body()` after `when().post()` | Move `body()` before `when()` |
| `dependsOnMethods` test not found | Check exact method name — case sensitive |
| Lombok getters missing in Maven | Add `annotationProcessorPaths` to compiler plugin |
| Wrong Java in Maven | Set `JAVA_HOME` in `~/.zshrc` |
| `TypeRef<List<X>> {}` error | Must be `TypeRef<List<X>>() {}` with `()` |
| Two `ObjectMapper` imports | Keep only `com.fasterxml.jackson.databind.ObjectMapper` |
| Double slash in URL `//` | Check endpoint enum for leading/trailing slashes |
| Token expired mid-test | Get fresh token in `@BeforeClass`, not hardcoded |

---

## Config Properties (`config.qa.properties`)
```properties
api.base.url=https://dummyjson.com
auth.username=emilys
auth.password=emilyspass
auth.login.path=/auth/login
auth.refresh.path=/auth/refresh
```
Switch env: `-Denv=dev` → loads `config.dev.properties`

---

## Module Dependencies
```
core  → rest-assured, jackson-databind
api   → core, rest-assured, jackson-databind, lombok, testng, json-schema-validator
```

---

## Parallel Execution + ThreadLocal

### The Problem
Two tests running at the same time sharing one variable:
```
Thread 1 (UserTest) → stores token → Thread 2 (CartTest) overwrites it → Thread 1 reads wrong token
```

### ThreadLocal — one copy per thread
```java
public class TokenHolder {
    private static final ThreadLocal<String> accessToken = new ThreadLocal<>();

    public static void set(String token) { accessToken.set(token); }
    public static String get()           { return accessToken.get(); }
    public static void clear()           { accessToken.remove(); }  // always clean up
}
```

### testng.xml — parallel by class (safest for API tests)
```xml
<!DOCTYPE suite SYSTEM "http://testng.org/testng-1.0.dtd">
<suite name="API Suite" parallel="classes" thread-count="3">
    <test name="API Tests">
        <classes>
            <class name="tests.UserCrudTest"/>
            <class name="tests.AuthCartTest"/>
            <class name="tests.ProductSchemaTest"/>
        </classes>
    </test>
</suite>
```

| Mode | Meaning |
|---|---|
| `parallel="methods"` | Each `@Test` runs in its own thread |
| `parallel="classes"` | Each class runs in its own thread |
| `parallel="tests"` | Each `<test>` block runs in its own thread |

### Wire testng.xml to Maven (api/pom.xml)
```xml
<build>
    <plugins>
        <plugin>
            <groupId>org.apache.maven.plugins</groupId>
            <artifactId>maven-surefire-plugin</artifactId>
            <version>3.5.4</version>
            <configuration>
                <suiteXmlFiles>
                    <suiteXmlFile>src/test/resources/testng.xml</suiteXmlFile>
                </suiteXmlFiles>
            </configuration>
        </plugin>
    </plugins>
</build>
```

### BaseTest with ThreadLocal (for parallel="methods")
```java
public class BaseTest {

    @BeforeMethod
    public void setUp() {
        String token = loginClient.login(
            LoginRequest.builder().username("emilys").password("emilyspass").build()
        ).getAccessToken();
        TokenHolder.set(token);
    }

    @AfterMethod
    public void tearDown() {
        TokenHolder.clear();  // prevents memory leak
    }
}

public class AuthCartTest extends BaseTest {
    @Test
    public void testCart() {
        given()
            .spec(RequestSpecFactory.getDefaultSpec())
            .header("Authorization", "Bearer " + TokenHolder.get())
            .when().get("/auth/carts/user/1");
    }
}
```

### When to use what
| Scenario | Approach |
|---|---|
| Independent tests, no shared state | `parallel="classes"` — just works |
| Multiple `@Test` share a token | `ThreadLocal` in `BaseTest` |
| CRUD chain with `dependsOnMethods` | Do NOT parallelize — keep sequential |
| One login per class | `@BeforeClass` is fine — class runs on one thread |
| Fresh login per test method | `@BeforeMethod` + `ThreadLocal` |

### Base Client and Base Test — when to add
Add **BaseApiClient** when 3+ clients repeat the same spec/retry/logging setup:
```java
public abstract class BaseApiClient {
    protected final RequestSpecification spec = RequestSpecFactory.getDefaultSpec();
    protected final RequestSpecification authSpec = RequestSpecFactory.getAuthSpec();
}
public class CartClient extends BaseApiClient {
    public Response getCarts() {
        return given().spec(spec).when().get("/carts");
    }
}
```

Add **BaseTest** when 3+ test classes repeat the same `@BeforeClass`/`@AfterClass` (common when adding Allure/Extent reporting or parallel config):
```java
public abstract class BaseTest {
    @BeforeClass
    public void setUp() { /* common setup once */ }

    @AfterClass
    public void tearDown() { /* common cleanup */ }
}
public class UserCrudTest extends BaseTest {
    // no @BeforeClass needed
}
```