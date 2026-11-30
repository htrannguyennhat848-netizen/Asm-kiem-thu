package vn.classic.selenium;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Khu vực khách hàng (đăng nhập khachhang một lần cho cả lớp). */
class CustomerAreaSeleniumTest extends SharedLoginBase {

    @Override protected String role() { return "customer"; }
    @Override protected String username() { return "khachhang"; }

    @ParameterizedTest(name = "Khách hàng mở {0} thấy tiêu đề chứa \"{1}\"")
    @CsvSource(delimiter = '|', value = {
            "/account/orders|Đơn hàng của tôi",
            "/account/history|Đánh giá",
            "/account/cart|Giỏ hàng của bạn",
            "/account/profile|Thông tin cá nhân"})
    @DisplayName("CUS: Các trang của khách hàng mở được")
    void customerPagesOpen(String path, String heading) {
        open(path);
        assertTrue(h1().contains(heading), "Tiêu đề trang " + path + ": " + h1());
    }

    @Test
    @DisplayName("CUS-05: Khách hàng không vào được khu vực Nhân viên")
    void customerCannotOpenStaffArea() {
        open("/staff/orders");
        assertErrorPage();
    }

    @Test
    @DisplayName("CUS-06: Khách hàng không vào được khu vực Admin")
    void customerCannotOpenAdminArea() {
        open("/admin/logs");
        assertErrorPage();
    }

    @Test
    @DisplayName("CUS-07: Hồ sơ hiển thị sẵn họ tên hiện tại")
    void profileShowsCurrentName() {
        open("/account/profile");
        WebElement name = wait.until(ExpectedConditions.presenceOfElementLocated(
                By.cssSelector("form.stack input[name='name']")));
        assertFalse(name.getAttribute("value").trim().isEmpty(), "Họ tên phải có sẵn trong hồ sơ");
    }

    @Test
    @DisplayName("CUS-08: Số điện thoại sai định dạng bị trình duyệt chặn")
    void profileInvalidPhoneIsBlocked() {
        open("/account/profile");
        WebElement phone = wait.until(ExpectedConditions.presenceOfElementLocated(
                By.cssSelector("form.stack input[name='phone']")));
        ((JavascriptExecutor) driver).executeScript("arguments[0].value='abc';", phone);
        Boolean valid = (Boolean) ((JavascriptExecutor) driver).executeScript("return arguments[0].checkValidity();", phone);
        assertFalse(valid, "Số điện thoại 'abc' phải không hợp lệ");
    }

    
}
