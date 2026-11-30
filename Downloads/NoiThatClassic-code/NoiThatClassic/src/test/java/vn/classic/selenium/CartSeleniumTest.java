package vn.classic.selenium;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** CRUD giỏ hàng của khách hàng: thêm - xem - sửa số lượng - xóa. */
class CartSeleniumTest extends BaseSeleniumTest {

    private static final By LINE = By.cssSelector("article.cart-line");
    private static final By QTY = By.cssSelector("article.cart-line input[name='quantity']");
    private static final By UPDATE = By.cssSelector("article.cart-line button[name='action'][value='update']");

    /** Giỏ lưu trong database nên dọn sạch trước khi test. */
    private void clearCart() {
        for (int i = 0; i < 20; i++) {
            open("/account/cart");
            if (driver.findElements(LINE).isEmpty()) return;
            jsSetValue(driver.findElement(QTY), "0");
            jsClick(driver.findElement(UPDATE));
            wait.until(ExpectedConditions.stalenessOf(driver.findElement(LINE)));
        }
    }

    /** Thêm sản phẩm còn hàng đầu tiên (không có nhãn "Tạm hết hàng") vào giỏ. */
    private void addFirstAvailableProduct() {
        open("/products");
        wait.until(ExpectedConditions.presenceOfElementLocated(By.cssSelector("article.product-card")));
        String href = null;
        for (WebElement card : driver.findElements(By.cssSelector("article.product-card"))) {
            if (card.findElements(By.cssSelector(".product-badge")).isEmpty()) {
                href = card.findElement(By.cssSelector(".product-copy h3 a")).getAttribute("href");
                break;
            }
        }
        if (href == null) throw new AssertionError("Không có sản phẩm nào còn hàng để thêm vào giỏ");
        driver.get(href);
        WebElement add = wait.until(ExpectedConditions.presenceOfElementLocated(
                By.cssSelector("form[action$='/account/cart'] button")));
        jsClick(add);
        wait.until(ExpectedConditions.urlContains("/account/cart"));
    }

    @Test
    @DisplayName("Thêm vào giỏ, sửa số lượng thành 3, rồi xóa khỏi giỏ")
    void addUpdateRemove() {
        loginAndWait("customer", "khachhang");
        clearCart();

        addFirstAvailableProduct();
        open("/account/cart");
        wait.until(ExpectedConditions.presenceOfElementLocated(LINE));
        assertEquals(1, driver.findElements(LINE).size());

        WebElement qty = driver.findElement(QTY);
        jsSetValue(qty, "3");
        jsClick(driver.findElement(UPDATE));
        wait.until(ExpectedConditions.stalenessOf(qty));
        assertEquals("3", wait.until(ExpectedConditions.presenceOfElementLocated(QTY)).getAttribute("value"));

        jsSetValue(driver.findElement(QTY), "0");   // số lượng 0 = xóa dòng
        jsClick(driver.findElement(UPDATE));
        wait.until(ExpectedConditions.numberOfElementsToBe(LINE, 0));
    }
}
