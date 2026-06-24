# 20-Minute Single Problem Framework Guide

Use this when given one problem statement and limited time.

---

## Mins 0–2 — Read + Plan (don't touch IntelliJ yet)

Identify from problem statement:
- Base URL
- Endpoint + HTTP method
- Auth needed? (yes/no)
- What to validate?

**Say:** *"Let me understand the requirement before writing any code."*

---

## Mins 2–7 — Maven Setup

1. New Maven project in IntelliJ
2. Fix `pom.xml`:
   - `<packaging>pom</packaging>`
   - Lombok + TestNG in `<dependencyManagement>`
   - `maven-compiler-plugin 3.13.0` with `annotationProcessorPaths` for Lombok
   - `<maven.compiler.release>21</maven.compiler.release>`
3. Add single `api` module (skip `core`/`ui` if time is tight — mention it)

**Say:** *"In a real framework I'd have a multi-module structure with a `core` module. For this problem I'll keep it single module and call out where I'd extract shared utilities."*

---

## Mins 7–17 — Build the 6 Layers in Order

| Step | File | Time | Key rule |
|---|---|---|---|
| 1 | `ConfigManager` + `config.qa.properties` | 2 mins | Singleton, reads env-specific properties |
| 2 | `RequestSpecFactory` | 1 min | Centralised spec, built on top of ConfigManager |
| 3 | `EndPoint.java` | 1 min | `{placeholder}` for path params |
| 4 | Request + Response POJO | 2 mins | `@Data @Builder` / `@JsonIgnoreProperties` |
| 5 | Client | 2 mins | Returns raw `Response`, no assertions |
| 6 | Validator | 3 mins | Assertions with messages, iterate ALL list items |
| 7 | Test class | 2 mins | `@BeforeClass` init, `@Test` wire client + validator |

### ConfigManager
```java
public class ConfigManager {

    private static volatile ConfigManager instance;
    private final Properties properties = new Properties();

    private ConfigManager() {
        String env = System.getProperty("env", "qa");
        String fileName = "config." + env + ".properties";
        try (InputStream is = getClass().getClassLoader().getResourceAsStream(fileName)) {
            if (is == null) throw new RuntimeException("Config file not found: " + fileName);
            properties.load(is);
        } catch (IOException e) {
            throw new RuntimeException("Failed to load config: " + fileName, e);
        }
    }

    public static ConfigManager getInstance() {
        if (instance == null) {
            synchronized (ConfigManager.class) {
                if (instance == null) instance = new ConfigManager();
            }
        }
        return instance;
    }

    public String get(String key) {
        String value = properties.getProperty(key);
        if (value == null) throw new RuntimeException("Key not found in config: " + key);
        return value;
    }
}
```

**Say:** *"Singleton with double-checked locking — thread-safe without synchronizing every `get()` call. Env-switching via `-Denv=qa` means no code change between environments."*

### config.qa.properties (`src/main/resources/`)
```properties
api.base.url=https://dummyjson.com
auth.username=emilys
auth.password=emilyspass
auth.login.path=/auth/login
```

### RequestSpecFactory
```java
public class RequestSpecFactory {

    private static RequestSpecification defaultSpec;

    public static RequestSpecification getDefaultSpec() {
        if (defaultSpec == null) {
            defaultSpec = new RequestSpecBuilder()
                    .setBaseUri(ConfigManager.getInstance().get("api.base.url"))
                    .setContentType(ContentType.JSON)
                    .addFilter(new RequestLoggingFilter())
                    .addFilter(new ResponseLoggingFilter())
                    .build();
        }
        return defaultSpec;
    }
}
```

**Say:** *"Centralised spec — if base URL or auth header changes, I update one place, not every client."*

### Sanity check before building clients
```java
@Test
public void sanityCheck() {
    given()
        .spec(RequestSpecFactory.getDefaultSpec())
    .when()
        .get("/products/1")
    .then()
        .statusCode(200);
}
```
Green here = backbone is solid. Then build clients on top.

---

## Mins 17–20 — Run + Talk Through Output

```bash
mvn clean install
```

While it runs, say:
- *"Client returns raw Response — SRP, validator owns assertions"*
- *"Used `pathParam` not `queryParam` because the placeholder is in the URL path"*
- *"Iterated all items in the list, not just index 0"*

---

## What to Skip (and Say Why)

| Skip | Say |
|---|---|
| `core` module | *"Would extract to core in production for reuse across modules"* |
| `TokenManager` | *"For a full suite I'd use a singleton with auto-refresh — here I fetch token in `@BeforeClass`"* |
| `testng.xml` | *"Would add for parallel execution — defaulting to surefire for now"* |
| Schema validation | *"Would add JSON schema file for contract testing in a real suite"* |

Skipping with a reason shows you know the pattern — you're just time-boxing.

---

## Bare Minimum That MUST Work

```
EndPoint → Client → Validator → Test → mvn passes
```

Everything else is bonus.

---

## Key Things to Say for Design Decisions

| Decision | Say |
|---|---|
| Raw `Response` from client | *"SRP — client makes the HTTP call, validator decides what's correct. Keeps client reusable for negative tests too."* |
| `@Builder` on request POJO | *"Readable test code, avoids telescoping constructors, easy to add optional fields."* |
| `@JsonIgnoreProperties` | *"API responses have many fields. Without this, Jackson throws on unknown fields and breaks tests when API evolves."* |
| `pathParam` not `queryParam` | *"`/users/{id}` is a path parameter. Wrong choice gives 404."* |
| Iterate ALL list items | *"Validating only index 0 hides bugs in the rest. Full iteration gives real coverage."* |
| `Boolean` not `boolean` | *"Wrapper can be null — correct when the field is absent in the response."* |
