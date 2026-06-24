# UI Automation Framework Guide

Use this when: building a Selenium + TestNG POM framework from scratch, explaining design decisions in interview, or adding new page objects and tests.

---

## Architecture

```
DriverFactory → BaseTest → BasePage → PageObject → Test
```

```
ui/src/main/java/com/ui/automation/
├── driver/
│   ├── Browser.java          ← enum: CHROME, FIREFOX, EDGE, SAFARI
│   └── DriverFactory.java    ← ThreadLocal, createDriver, quit
└── pages/
    └── BasePage.java         ← click, type, getText, isDisplayed, waits

ui/src/test/java/com/ui/automation/
├── base/
│   └── BaseTest.java         ← @BeforeMethod, @AfterMethod, screenshot
└── tests/
    └── WeatherTest.java      ← @Test, @DataProvider, extends BaseTest
```

---

## Maven Setup

```xml
<dependencies>
    <dependency>
        <groupId>org.seleniumhq.selenium</groupId>
        <artifactId>selenium-java</artifactId>
        <version>4.21.0</version>
    </dependency>
    <dependency>
        <groupId>org.testng</groupId>
        <artifactId>testng</artifactId>
        <version>7.10.2</version>
        <scope>test</scope>
    </dependency>
</dependencies>
```

---

## DriverFactory

```java
public final class DriverFactory {

    private static final ThreadLocal<WebDriver> driver = new ThreadLocal<>();

    private DriverFactory() {}

    public static void initDriver() {
        Browser browser = Browser.valueOf(
            System.getProperty("browser", "chrome").toUpperCase());
        boolean headless = Boolean.parseBoolean(
            System.getProperty("headless", "false"));
        driver.set(createDriver(browser, headless));
    }

    public static WebDriver getDriver() { return driver.get(); }

    public static void quitDriver() {
        if (driver.get() != null) {
            driver.get().quit();
            driver.remove();   // prevents memory leak in thread pools
        }
    }

    private static WebDriver createDriver(Browser browser, boolean headless) {
        return switch (browser) {
            case CHROME -> {
                ChromeOptions o = new ChromeOptions();
                o.addArguments("--start-maximized");
                if (headless) o.addArguments("--headless", "--no-sandbox", "--disable-dev-shm-usage");
                yield new ChromeDriver(o);
            }
            case FIREFOX -> {
                FirefoxOptions o = new FirefoxOptions();
                if (headless) o.addArguments("--headless");
                yield new FirefoxDriver(o);
            }
            case EDGE -> {
                EdgeOptions o = new EdgeOptions();
                o.addArguments("--start-maximized");
                if (headless) o.addArguments("--headless");
                yield new EdgeDriver(o);
            }
            case SAFARI -> new SafariDriver();
        };
    }
}
```

**Key points:**
- `ThreadLocal` — each thread gets its own WebDriver, safe for parallel
- `driver.remove()` — must call after quit to prevent memory leak
- `final` class + `private` constructor — utility class, not instantiable
- `Browser.valueOf()` — typo in `-Dbrowser=crome` fails fast with clear error
- Switch on enum — adding new browser without handling it = compile error
- No WebDriverManager — Selenium 4.6+ has Selenium Manager built-in

---

## BaseTest (`src/test/java`)

```java
public class BaseTest {
    protected WebDriver driver;

    @BeforeMethod
    public void setUp() {
        DriverFactory.initDriver();
        driver = DriverFactory.getDriver();
        driver.get(ConfigManager.getInstance().get("ui.base.url"));
    }

    @AfterMethod
    public void tearDown(ITestResult result) {
        if (result.getStatus() == ITestResult.FAILURE)
            takeScreenshot(result.getName());
        DriverFactory.quitDriver();
    }

    protected void takeScreenshot(String testName) {
        try {
            File src = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);
            Path dest = Paths.get("target", "screenshots", testName + ".png");
            Files.createDirectories(dest.getParent());
            Files.copy(src.toPath(), dest);
        } catch (IOException e) {
            System.err.println("Screenshot failed: " + e.getMessage());
        }
    }
}
```

**Key points:**
- `@BeforeMethod` — fresh browser per test method
- `@AfterMethod` with `ITestResult` — screenshot only on failure
- `protected WebDriver driver` — accessible to all child test classes
- URL from `ConfigManager` — env-specific, not hardcoded

---

## BasePage (`src/main/java`)

```java
public class BasePage {
    protected final WebDriver driver;
    protected final WebDriverWait wait;

    public BasePage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    protected void click(By locator) { waitForClickable(locator).click(); }

    protected void type(By locator, String text) {
        WebElement el = waitForVisible(locator);
        el.clear();
        el.sendKeys(text);
    }

    protected String getText(By locator) { return waitForVisible(locator).getText(); }

    protected boolean isDisplayed(By locator) {
        try { return waitForVisible(locator).isDisplayed(); }
        catch (Exception e) { return false; }
    }

    protected String getCurrentUrl() { return driver.getCurrentUrl(); }

    protected void scrollIntoView(By locator) {
        WebElement el = waitForVisible(locator);
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block:'center'});", el);
    }

    protected void waitForUrlToContain(String text) {
        new WebDriverWait(driver, Duration.ofSeconds(30))
                .pollingEvery(Duration.ofSeconds(2))
                .until(ExpectedConditions.urlContains(text));
    }

    private WebElement waitForVisible(By locator) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    private WebElement waitForClickable(By locator) {
        return wait.until(ExpectedConditions.elementToBeClickable(locator));
    }
}
```

**Key points:**
- All waits are implicit via `WebDriverWait` — no `Thread.sleep` ever
- `type()` clears before sending keys — avoids appending to existing text
- `isDisplayed()` returns false on timeout — safe for conditional checks
- `waitForUrlToContain()` uses 30s/2s poll — for slow page navigations
- `private` wait methods — page objects call `click/type/getText`, not raw waits

---

## Page Object Pattern

```java
public class WeatherSearchTopNav extends BasePage {

    // locators — private static final, never exposed outside
    private static final By SEARCH_FIELD = By.xpath("//input[@placeholder='Search City']");
    private static final By FIRST_RESULT  = By.xpath("(//div[@class='text-base font-medium text-white'])[1]");

    public WeatherSearchTopNav(WebDriver driver) { super(driver); }

    // business methods — test reads like plain English
    public void searchCity(String city) { type(SEARCH_FIELD, city); }
    public String getFirstResultCityName() { return getText(FIRST_RESULT); }
    public void searchDropDownClick() { click(FIRST_RESULT); }
}
```

**Rules:**
- Locators `private static final` — never leak outside page class
- Methods are business actions, not Selenium actions (`searchCity` not `typeInSearchField`)
- Constructor always calls `super(driver)`
- No assertions in page objects — test owns assertions

---

## Test Class Pattern

```java
public class WeatherTest extends BaseTest {

    private WeatherSearchTopNav weatherSearchTopNav;
    private WeatherDetailsPage weatherDetailsPage;

    @BeforeMethod
    public void initPage() {
        weatherSearchTopNav = new WeatherSearchTopNav(driver);
        weatherDetailsPage = new WeatherDetailsPage(driver);
    }

    @DataProvider(name = "cityData")
    public Object[][] cityData() {
        return new Object[][] {
                {"Dubai"},
                {"London"}
        };
    }

    @Test(dataProvider = "cityData")
    public void searchWeather(String city) {
        weatherSearchTopNav.searchCity(city);

        String firstResult = weatherSearchTopNav.getFirstResultCityName();
        Assert.assertTrue(firstResult.contains(city),
                "First result mismatch, actual: " + firstResult);

        weatherSearchTopNav.searchDropDownClick();

        String currentUrl = weatherDetailsPage.waitAndGetCurrentUrl();
        Assert.assertTrue(currentUrl.contains("city"),
                "URL mismatch, actual: " + currentUrl);

        weatherDetailsPage.daysFromTodayClick(2);

        Assert.assertTrue(weatherDetailsPage.isEveningTempSet(),
                "Evening temp not set for: " + city);
    }
}
```

---

## Run Commands

```bash
mvn test -Dtest=WeatherTest                         # run test
mvn test -Dtest=WeatherTest -Dbrowser=firefox       # switch browser
mvn test -Dtest=WeatherTest -Dheadless=true         # CI mode
mvn test -Dtest=WeatherTest#searchWeather           # specific method
```

---

## Key Design Decisions — What to Say

| Decision | Say |
|---|---|
| ThreadLocal | *"Each parallel thread gets its own WebDriver — no sharing, no overwriting"* |
| `driver.remove()` | *"ThreadLocal holds reference even after quit — remove() prevents memory leak"* |
| BasePage | *"Centralises waits — no raw findElement or Thread.sleep in page objects or tests"* |
| BaseTest | *"Lifecycle in one place — all test classes get screenshot on failure for free"* |
| `isDisplayed` returns false | *"Safe for conditional checks — no try-catch in test code"* |
| No WebDriverManager | *"Selenium 4.6+ has Selenium Manager built-in — same job, no extra dependency"* |
| `private` constructor on DriverFactory | *"Pure static utility — no one should instantiate it"* |
| `Browser.valueOf()` | *"Typo in -Dbrowser flag fails fast with clear error instead of silently using Chrome"* |
| `@DataProvider` | *"Data-driven — add a city row, test runs again. No code duplication"* |
| `waitForUrlToContain` 30s/2s | *"Page navigation is slow — 30s max wait, poll every 2s instead of 500ms default"* |

---

## Common Mistakes

| Mistake | Fix |
|---|---|
| `Thread.sleep()` in tests | Use `WebDriverWait` with `ExpectedConditions` |
| Asserting in page objects | Assertions belong in test class only |
| `findElement` in test | Always go through BasePage methods |
| Not calling `driver.remove()` | Memory leak in parallel runs |
| Hardcoding URL in BaseTest | Read from `ConfigManager` / `config.qa.properties` |
| Same locator defined twice | Single `private static final By` per element |
| Checking URL immediately after click | Use `waitForUrlToContain()` first |

---

## config.qa.properties

```properties
ui.base.url=https://openweathermap.org
```

Switch env: `mvn test -Denv=prod` → loads `config.prod.properties`