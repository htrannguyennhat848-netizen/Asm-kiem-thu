package vn.classic.selenium;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

/**
 * Lớp nền cho mọi test Selenium của web Classic Living.
 * Tùy chọn (-D):  base.url (mặc định http://localhost:8080/NoiThatClassic)
 *                 browser = chrome | edge     headless = true | false
 */
public abstract class BaseSeleniumTest {

    protected static final String BASE_URL =
            System.getProperty("base.url", "http://localhost:8080/NoiThatClassic").replaceAll("/+$", "");
    protected static final String PASSWORD = "123456"; // mật khẩu các tài khoản mẫu

    /** Nút Đăng xuất trên thanh menu (chỉ có khi đã đăng nhập). */
    protected static final By LOGOUT = By.cssSelector("form[action$='/logout'] button");
    protected static final By LOGIN_LINK = By.cssSelector("a.login-link");
    protected static final By NOTICE = By.cssSelector("div.notice");

    protected WebDriver driver;
    protected WebDriverWait wait;

    @BeforeEach
    void startBrowser() {
        boolean headless = Boolean.parseBoolean(System.getProperty("headless", "false"));
        String browser = System.getProperty("browser", "chrome").toLowerCase();
        if (browser.equals("edge")) {
            EdgeOptions options = new EdgeOptions();
            if (headless) options.addArguments("--headless=new", "--no-sandbox", "--disable-dev-shm-usage");
            options.addArguments("--window-size=1400,1000", "--lang=vi");
            driver = new EdgeDriver(options);
        } else {
            ChromeOptions options = new ChromeOptions();
            if (headless) options.addArguments("--headless=new", "--no-sandbox", "--disable-dev-shm-usage");
            options.addArguments("--window-size=1400,1000", "--lang=vi");
            driver = new ChromeDriver(options);
        }
        wait = new WebDriverWait(driver, Duration.ofSeconds(20));
    }

    @AfterEach
    void stopBrowser() {
        if (driver != null) driver.quit();
    }

    protected void open(String path) {
        driver.get(BASE_URL + path);
    }

    /** Bấm bằng JavaScript để không bị hiệu ứng/menu che nút. */
    protected void jsClick(WebElement element) {
        ((JavascriptExecutor) driver).executeScript("arguments[0].click();", element);
    }

    protected void jsSetValue(WebElement element, String value) {
        ((JavascriptExecutor) driver).executeScript("arguments[0].value = arguments[1];", element, value);
    }

    protected void type(String css, String value) {
        WebElement field = wait.until(ExpectedConditions.presenceOfElementLocated(By.cssSelector(css)));
        field.clear();
        field.sendKeys(value);
    }

    protected String text(WebElement element) {
        String t = element.getAttribute("textContent");
        return t == null ? "" : t.trim();
    }

    /** Đăng nhập: role = customer | staff | manager | admin. */
    protected void login(String role, String username, String password) {
        open("/login?role=" + role);
        type("form.stack input[name='username']", username);
        type("form.stack input[name='password']", password);
        jsClick(driver.findElement(By.cssSelector("form.stack > button")));
    }

    protected void loginAndWait(String role, String username) {
        login(role, username, PASSWORD);
        wait.until(ExpectedConditions.presenceOfElementLocated(LOGOUT));
    }

    protected String noticeText() {
        return text(wait.until(ExpectedConditions.presenceOfElementLocated(NOTICE)));
    }

    protected static String unique() {
        return String.valueOf(System.currentTimeMillis());
    }
}
