package vn.classic.selenium;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.TestInstance;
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

import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Lớp nền cho các test "khu vực theo quyền": đăng nhập MỘT LẦN cho cả lớp
 * (web giới hạn 30 lần POST đăng nhập mỗi 15 phút, nên không đăng nhập lại ở từng test).
 */
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
abstract class SharedLoginBase {

    protected static final String BASE_URL =
            System.getProperty("base.url", "http://localhost:8080/NoiThatClassic").replaceAll("/+$", "");
    protected static final String PASSWORD = "123456";

    protected WebDriver driver;
    protected WebDriverWait wait;

    /** customer | staff | manager | admin */
    protected abstract String role();

    protected abstract String username();

    @BeforeAll
    void startBrowserAndLogin() {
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
        wait = new WebDriverWait(driver, Duration.ofSeconds(10));

        open("/login?role=" + role());
        WebElement user = wait.until(ExpectedConditions.presenceOfElementLocated(
                By.cssSelector("form.stack input[name='username']")));
        user.sendKeys(username());
        driver.findElement(By.cssSelector("form.stack input[name='password']")).sendKeys(PASSWORD);
        jsClick(driver.findElement(By.cssSelector("form.stack > button")));
        wait.until(ExpectedConditions.presenceOfElementLocated(By.cssSelector("form[action$='/logout'] button")));
    }

    @AfterAll
    void stopBrowser() {
        if (driver != null) driver.quit();
    }

    protected void open(String path) {
        driver.get(BASE_URL + path);
    }

    protected void jsClick(WebElement element) {
        ((JavascriptExecutor) driver).executeScript("arguments[0].click();", element);
    }

    protected String text(WebElement element) {
        String t = element.getAttribute("textContent");
        return t == null ? "" : t.replaceAll("\\s+", " ").trim();
    }

    protected String h1() {
        return text(wait.until(ExpectedConditions.presenceOfElementLocated(By.tagName("h1"))));
    }

    /** Trang lỗi 403/404 của web có tiêu đề "Vui lòng kiểm tra lại." */
    protected void assertErrorPage() {
        WebElement title = wait.until(ExpectedConditions.presenceOfElementLocated(
                By.cssSelector("main.error-page h1")));
        assertTrue(text(title).contains("Vui lòng kiểm tra lại"), "Phải hiện trang lỗi");
    }
}
