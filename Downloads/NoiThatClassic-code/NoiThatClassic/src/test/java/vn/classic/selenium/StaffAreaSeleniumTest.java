package vn.classic.selenium;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertTrue;

/** Khu vực Nhân viên (đăng nhập nhanvien một lần cho cả lớp). */
class StaffAreaSeleniumTest extends SharedLoginBase {

    @Override protected String role() { return "staff"; }
    @Override protected String username() { return "nhanvien"; }

    @ParameterizedTest(name = "Nhân viên mở {0} thấy tiêu đề chứa \"{1}\"")
    @CsvSource(delimiter = '|', value = {
            "/staff/orders|Quản lý đơn hàng",
            "/staff/new-order|Tạo đơn tại quầy",
            "/staff/stock|Tra cứu tồn kho",
            "/staff/messages|Liên hệ khách hàng"})
    @DisplayName("STF: Các trang của Nhân viên mở được")
    void staffPagesOpen(String path, String heading) {
        open(path);
        assertTrue(h1().contains(heading), "Tiêu đề trang " + path + ": " + h1());
    }

    @Test
    @DisplayName("STF-05: Nhân viên không vào được khu vực Quản lý")
    void staffCannotOpenManagerArea() {
        open("/manager/products");
        assertErrorPage();
    }
}
