package vn.classic.selenium;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.openqa.selenium.By;
import org.openqa.selenium.support.ui.ExpectedConditions;

import java.util.concurrent.ThreadLocalRandom;

import static org.junit.jupiter.api.Assertions.assertTrue;

/** Đăng ký / đăng nhập / đăng xuất. Mật khẩu các tài khoản mẫu: 123456. */
class AuthSeleniumTest extends BaseSeleniumTest {

    @ParameterizedTest(name = "Đăng nhập nhóm {0} bằng tài khoản {1}")
    @CsvSource({"customer,khachhang", "staff,nhanvien", "manager,quanly", "admin,admin"})
    @DisplayName("Đăng nhập đúng cho từng nhóm quyền, sau đó đăng xuất")
    void loginEachRoleThenLogout(String role, String username) {
        loginAndWait(role, username);
        assertTrue(driver.findElements(By.cssSelector("form[action$='/logout'] button")).size() > 0);

        jsClick(driver.findElement(LOGOUT));
        wait.until(ExpectedConditions.presenceOfElementLocated(LOGIN_LINK));
    }

    @Test
    @DisplayName("Đăng nhập sai mật khẩu phải báo lỗi")
    void loginWrongPassword() {
        login("customer", "khachhang", "SaiMatKhau999");
        assertTrue(noticeText().contains("chưa đúng"));
    }

    @Test
    @DisplayName("Đăng nhập chọn sai nhóm quyền phải báo lỗi")
    void loginWrongRoleTab() {
        login("admin", "khachhang", PASSWORD);   // tài khoản khách nhưng chọn tab Admin
        assertTrue(noticeText().contains("nhóm quyền khác"));
    }

    private void fillRegister(String name, String email, String phone, String user, String pass, String confirm) {
        open("/register");
        type("form.stack input[name='name']", name);
        type("form.stack input[name='email']", email);
        type("form.stack input[name='phone']", phone);
        type("form.stack input[name='username']", user);
        type("form.stack input[name='password']", pass);
        type("form.stack input[name='confirm']", confirm);
        jsClick(driver.findElement(By.cssSelector("form.stack > button")));
    }

    @Test
    @DisplayName("Đăng ký tài khoản khách mới thành công")
    void registerNewCustomer() {
        String u = unique();
        String phone = "09" + ThreadLocalRandom.current().nextInt(10_000_000, 99_999_999);
        fillRegister("Nguyen Selenium", "sel" + u + "@example.com", phone, "sel" + u, "Test@123", "Test@123");
        wait.until(ExpectedConditions.urlContains("/login"));
        assertTrue(noticeText().contains("Đăng ký thành công"));
    }

    @Test
    @DisplayName("Đăng ký với mật khẩu nhập lại không khớp phải báo lỗi")
    void registerPasswordMismatch() {
        String u = unique();
        String phone = "09" + ThreadLocalRandom.current().nextInt(10_000_000, 99_999_999);
        fillRegister("Nguyen Selenium", "sel" + u + "@example.com", phone, "sel" + u, "Test@123", "Test@124");
        assertTrue(noticeText().contains("chưa trùng nhau"));
    }
}
