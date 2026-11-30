package vn.classic.selenium;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.openqa.selenium.By;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Khu vực Quản lý (đăng nhập quanly một lần cho cả lớp). */
class ManagerAreaSeleniumTest extends SharedLoginBase {

    @Override protected String role() { return "manager"; }
    @Override protected String username() { return "quanly"; }

    @ParameterizedTest(name = "Quản lý mở {0} thấy tiêu đề chứa \"{1}\"")
    @CsvSource(delimiter = '|', value = {
            "/manager|Hoạt động cửa hàng",
            "/manager/products|Quản lý sản phẩm",
            "/manager/categories|Quản lý danh mục",
            "/manager/inventory|kiểm kê",
            "/manager/customers|Quản lý khách hàng",
            "/manager/returns|Xử lý đổi trả"})
    @DisplayName("MGR: Các trang của Quản lý mở được")
    void managerPagesOpen(String path, String heading) {
        open(path);
        assertTrue(h1().contains(heading), "Tiêu đề trang " + path + ": " + h1());
    }

    @Test
    @DisplayName("MGR-07: Quản lý không vào được khu vực Admin")
    void managerCannotOpenAdminArea() {
        open("/admin/logs");
        assertErrorPage();
    }

}
