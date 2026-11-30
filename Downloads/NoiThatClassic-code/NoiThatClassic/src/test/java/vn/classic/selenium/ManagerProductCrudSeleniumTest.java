package vn.classic.selenium;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;

import static org.junit.jupiter.api.Assertions.assertTrue;

/** CRUD sản phẩm ở khu Quản lý (đăng nhập quanly): thêm - xem - sửa - ngừng bán. */
class ManagerProductCrudSeleniumTest extends BaseSeleniumTest {

    private static final By SAVE = By.cssSelector("form.wide-form > button");

    private By row(String name) {
        return By.xpath("//tr[contains(normalize-space(.), '" + name + "')]");
    }

    private void save() {
        jsClick(driver.findElement(SAVE));
        // Chủ động mở lại trang danh sách sản phẩm sau khi bấm lưu
        open("/manager/products");
    }

    private void openEdit(String name) {
        open("/manager/products");
        WebElement r = wait.until(ExpectedConditions.presenceOfElementLocated(row(name)));
        jsClick(r.findElement(By.xpath(".//a[contains(., 'Chỉnh sửa')]")));
        wait.until(ExpectedConditions.presenceOfElementLocated(By.cssSelector("form.wide-form")));
    }

    @Test
    @DisplayName("Thêm - sửa giá - ngừng bán sản phẩm")
    void createUpdateDisableProduct() {
        loginAndWait("manager", "quanly");
        String name = "Selenium Sofa " + unique();

        // --- Thêm ---
        open("/manager/product");
        type("form.wide-form input[name='name']", name);
        new Select(driver.findElement(By.name("category"))).selectByIndex(0);
        type("form.wide-form input[name='price']", "1500000");
        type("form.wide-form textarea[name='description']", "San pham do Selenium tao");
        save();
        wait.until(ExpectedConditions.presenceOfElementLocated(row(name)));   // thấy trong danh sách

        // --- Sửa giá ---
        openEdit(name);
        type("form.wide-form input[name='price']", "1600000");
        save();
        wait.until(ExpectedConditions.presenceOfElementLocated(row(name)));

        // --- Ngừng bán ---
        openEdit(name);
        WebElement active = driver.findElement(By.cssSelector("form.wide-form input[name='active']"));
        if (active.isSelected()) jsClick(active);
        save();

        String rowText = text(wait.until(ExpectedConditions.presenceOfElementLocated(row(name))));
        assertTrue(rowText.contains("Ngừng bán"), "Sản phẩm chưa chuyển sang Ngừng bán: " + rowText);
    }
}