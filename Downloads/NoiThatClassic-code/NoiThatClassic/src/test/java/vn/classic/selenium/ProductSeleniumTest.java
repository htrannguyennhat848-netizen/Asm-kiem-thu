package vn.classic.selenium;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Xem, tìm sản phẩm (cần đã chạy database/02-san-pham.sql). */
class ProductSeleniumTest extends BaseSeleniumTest {

    private static final By CARD = By.cssSelector("article.product-card");
    private static final By CARD_NAME = By.cssSelector(".product-copy h3");

    @Test
    @DisplayName("Trang sản phẩm hiển thị danh sách")
    void listShowsProducts() {
        open("/products");
        wait.until(ExpectedConditions.presenceOfElementLocated(CARD));
        assertFalse(driver.findElements(CARD).isEmpty());
    }

    @Test
    @DisplayName("Tìm từ khóa Nami chỉ ra sản phẩm Nami")
    void searchByKeyword() {
        open("/products?q=Nami");
        wait.until(ExpectedConditions.presenceOfElementLocated(CARD));
        List<WebElement> cards = driver.findElements(CARD);
        assertFalse(cards.isEmpty(), "Không tìm thấy sản phẩm Nami");
        for (WebElement card : cards) {
            String name = text(card.findElement(CARD_NAME));
            assertTrue(name.toLowerCase().contains("nami"), "Kết quả không khớp: " + name);
        }
    }

    @Test
    @DisplayName("Từ khóa không tồn tại thì không có sản phẩm")
    void searchNoResult() {
        open("/products?q=zzzzkhongcosanphamnaotenvay");
        assertEquals(0, driver.findElements(CARD).size());
    }

    @Test
    @DisplayName("Bấm vào sản phẩm mở đúng trang chi tiết")
    void openProductDetail() {
        open("/products");
        WebElement first = wait.until(ExpectedConditions.presenceOfElementLocated(CARD));
        String name = text(first.findElement(CARD_NAME));
        jsClick(first.findElement(By.cssSelector(".product-copy h3 a")));

        wait.until(ExpectedConditions.urlContains("/product?id="));
        String heading = text(wait.until(ExpectedConditions.presenceOfElementLocated(By.tagName("h1"))));
        assertEquals(name, heading);
    }
}
