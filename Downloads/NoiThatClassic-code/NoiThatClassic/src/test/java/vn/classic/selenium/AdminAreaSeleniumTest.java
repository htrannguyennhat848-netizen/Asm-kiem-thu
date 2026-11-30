package vn.classic.selenium;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertTrue;

/** Khu vực Admin (đăng nhập admin một lần cho cả lớp). */
class AdminAreaSeleniumTest extends SharedLoginBase {

    @Override protected String role() { return "admin"; }
    @Override protected String username() { return "admin"; }

    @ParameterizedTest(name = "Admin mở {0} thấy tiêu đề chứa \"{1}\"")
    @CsvSource(delimiter = '|', value = {
            "/admin|Hoạt động cửa hàng",
            "/admin/accounts|phân quyền",
            "/admin/logs|Nhật ký hoạt động",
            "/admin/settings|Cấu hình cửa hàng",
            "/admin/categories|Quản lý danh mục",
            "/admin/messages|Liên hệ khách hàng"})
    @DisplayName("ADM: Các trang của Admin mở được")
    void adminPagesOpen(String path, String heading) {
        open(path);
        assertTrue(h1().contains(heading), "Tiêu đề trang " + path + ": " + h1());
    }
}
