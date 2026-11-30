package vn.classic.selenium;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.support.ui.ExpectedConditions;

import static org.junit.jupiter.api.Assertions.assertTrue;

/** Phân quyền: chưa đăng nhập hoặc sai quyền thì không vào được khu vực riêng. */
class AccessControlSeleniumTest extends BaseSeleniumTest {

    @Test
    @DisplayName("Chưa đăng nhập vào khu vực riêng bị chuyển về trang đăng nhập")
    void guestIsRedirectedToLogin() {
        for (String path : new String[]{"/account/orders", "/staff", "/manager", "/admin"}) {
            open(path);
            wait.until(ExpectedConditions.urlContains("/login?role="));
            assertTrue(driver.getCurrentUrl().contains("/login?role="), path + " không chuyển về trang đăng nhập");
        }
    }

    @Test
    @DisplayName("Khách hàng vào khu vực Quản lý bị từ chối (403)")
    void customerCannotOpenManagerArea() {
        loginAndWait("customer", "khachhang");
        open("/manager/products");
        String src = driver.getPageSource();
        assertTrue(src.contains("403") || src.contains("không có quyền"),
                "Khách hàng không được vào /manager/products");
    }
}
