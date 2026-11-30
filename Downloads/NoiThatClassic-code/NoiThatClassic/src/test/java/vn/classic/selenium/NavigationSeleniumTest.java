package vn.classic.selenium;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Khách chưa đăng nhập: điều hướng, form, trang lỗi. Chỉ dùng GET nên không tốn lượt đăng nhập. */
class NavigationSeleniumTest extends BaseSeleniumTest {

    private String h1() {
        return text(wait.until(ExpectedConditions.presenceOfElementLocated(By.tagName("h1")))).replaceAll("\\s+", " ");
    }

    private boolean formIsValid(String formCss) {
        WebElement form = driver.findElement(By.cssSelector(formCss));
        return (Boolean) ((JavascriptExecutor) driver).executeScript("return arguments[0].checkValidity();", form);
    }

    @Test
    @DisplayName("NAV-01: Trang chủ hiển thị tiêu đề chính")
    void homePageLoads() {
        open("/home");
        assertTrue(h1().contains("Không gian mới"));
    }

    @Test
    @DisplayName("NAV-02: Menu 'Bộ sưu tập' mở trang sản phẩm")
    void menuOpensProducts() {
        open("/home");
        jsClick(driver.findElement(By.cssSelector("nav.main-nav a[href$='/products']")));
        wait.until(ExpectedConditions.urlContains("/products"));
        assertTrue(driver.getCurrentUrl().contains("/products"));
    }

    @Test
    @DisplayName("NAV-03: Menu 'Liên hệ' mở trang liên hệ")
    void menuOpensContact() {
        open("/home");
        jsClick(driver.findElement(By.cssSelector("nav.main-nav a[href$='/contact']")));
        wait.until(ExpectedConditions.urlContains("/contact"));
        assertTrue(h1().contains("Cùng chọn món đồ phù hợp"));
    }

    @Test
    @DisplayName("NAV-04: Bấm logo quay về trang chủ")
    void logoGoesHome() {
        open("/products");
        jsClick(driver.findElement(By.cssSelector("a.logo")));
        wait.until(ExpectedConditions.urlContains("/home"));
        assertTrue(driver.getCurrentUrl().contains("/home"));
    }

    @Test
    @DisplayName("NAV-05: Khách bấm giỏ hàng thì được chuyển tới đăng nhập")
    void guestCartGoesToLogin() {
        open("/home");
        jsClick(driver.findElement(By.cssSelector("a.cart-link")));
        wait.until(ExpectedConditions.urlContains("/login"));
        assertTrue(driver.getCurrentUrl().contains("role=customer"));
    }

    @Test
    @DisplayName("NAV-06: Trang đăng nhập có đủ 4 nhóm quyền")
    void loginPageHasFourRoleTabs() {
        open("/login");
        List<WebElement> tabs = driver.findElements(By.cssSelector("nav.role-tabs a"));
        assertEquals(4, tabs.size());
        assertEquals("Khách hàng", text(tabs.get(0)));
        assertEquals("Nhân viên", text(tabs.get(1)));
        assertEquals("Quản lý", text(tabs.get(2)));
        assertEquals("Admin", text(tabs.get(3)));
    }

    @Test
    @DisplayName("NAV-07: Form đăng ký có đủ ô bắt buộc")
    void registerPageHasRequiredFields() {
        open("/register");
        for (String name : new String[]{"name", "email", "phone", "username", "password", "confirm"}) {
            WebElement f = driver.findElement(By.cssSelector("form.stack input[name='" + name + "']"));
            assertNotNull(f.getAttribute("required"), "Ô " + name + " phải bắt buộc");
        }
    }

    @Test
    @DisplayName("NAV-08: Form đăng ký để trống thì trình duyệt không cho gửi")
    void registerEmptyFormIsInvalid() {
        open("/register");
        assertFalse(formIsValid("form.stack"));
    }

    @Test
    @DisplayName("NAV-09: Form đăng nhập để trống thì trình duyệt không cho gửi")
    void loginEmptyFormIsInvalid() {
        open("/login");
        assertFalse(formIsValid("form.stack"));
    }

    @Test
    @DisplayName("NAV-10: Trang quên mật khẩu mở được")
    void forgotPageOpens() {
        open("/forgot");
        assertTrue(h1().contains("Quên mật khẩu"));
        assertFalse(driver.findElements(By.cssSelector("form.stack input[name='username']")).isEmpty());
        assertFalse(driver.findElements(By.cssSelector("form.stack textarea[name='note']")).isEmpty());
    }

    @Test
    @DisplayName("NAV-11: Form liên hệ có 3 ô bắt buộc")
    void contactFormHasRequiredFields() {
        open("/contact");
        for (String css : new String[]{"input[name='name']", "input[name='email']", "textarea[name='message']"}) {
            WebElement f = driver.findElement(By.cssSelector("form.stack " + css));
            assertNotNull(f.getAttribute("required"), css + " phải bắt buộc");
        }
    }

    @Test
    @DisplayName("NAV-12: Đường dẫn không tồn tại hiện trang lỗi")
    void unknownUrlShowsErrorPage() {
        open("/khong-co-trang-nay");
        WebElement title = wait.until(ExpectedConditions.presenceOfElementLocated(By.cssSelector("main.error-page h1")));
        assertTrue(text(title).contains("Vui lòng kiểm tra lại"));
    }

    @Test
    @DisplayName("NAV-13: Sản phẩm không tồn tại hiện trang lỗi")
    void invalidProductIdShowsErrorPage() {
        open("/product?id=99999999");
        WebElement title = wait.until(ExpectedConditions.presenceOfElementLocated(By.cssSelector("main.error-page h1")));
        assertTrue(text(title).contains("Vui lòng kiểm tra lại"));
    }
}
