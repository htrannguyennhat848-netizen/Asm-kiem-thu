package vn.classic.selenium;

import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.NoAlertPresentException;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Lọc, sắp xếp và chi tiết sản phẩm (chỉ dùng GET). */
class ProductFilterSeleniumTest extends BaseSeleniumTest {

    private static final By CARD = By.cssSelector("article.product-card");

    private long digits(String s) {
        return Long.parseLong(s.replaceAll("[^0-9]", ""));
    }

    private List<Long> prices() {
        List<Long> result = new ArrayList<>();
        for (WebElement p : driver.findElements(By.cssSelector("article.product-card .product-price"))) {
            result.add(digits(text(p)));
        }
        return result;
    }

    @Test
    @DisplayName("FIL-01: Sắp xếp giá tăng dần")
    void sortPriceAscending() {
        open("/products?sort=price-asc");
        wait.until(ExpectedConditions.presenceOfElementLocated(CARD));
        List<Long> prices = prices();
        assertTrue(prices.size() >= 2, "Cần ít nhất 2 sản phẩm để so sánh thứ tự");
        for (int i = 0; i + 1 < prices.size(); i++) {
            assertTrue(prices.get(i) <= prices.get(i + 1), "Giá không tăng dần tại vị trí " + i);
        }
    }

    @Test
    @DisplayName("FIL-02: Sắp xếp giá giảm dần")
    void sortPriceDescending() {
        open("/products?sort=price-desc");
        wait.until(ExpectedConditions.presenceOfElementLocated(CARD));
        List<Long> prices = prices();
        assertTrue(prices.size() >= 2, "Cần ít nhất 2 sản phẩm để so sánh thứ tự");
        for (int i = 0; i + 1 < prices.size(); i++) {
            assertTrue(prices.get(i) >= prices.get(i + 1), "Giá không giảm dần tại vị trí " + i);
        }
    }

    @Test
    @DisplayName("FIL-03: Lọc theo danh mục")
    void filterByCategory() {
        open("/products");
        List<WebElement> links = driver.findElements(By.cssSelector("nav[aria-label='Chọn danh mục'] a[href*='category=']"));
        Assumptions.assumeFalse(links.isEmpty(), "Không có danh mục nào");
        WebElement first = links.get(0);
        String countText = text(first.findElement(By.cssSelector("small"))).replaceAll("[^0-9]", "");
        boolean hasProducts = !countText.isEmpty() && Long.parseLong(countText) > 0;
        driver.get(first.getAttribute("href"));
        assertTrue(driver.getCurrentUrl().contains("category="));
        if (hasProducts) {
            wait.until(ExpectedConditions.presenceOfElementLocated(CARD));
            assertFalse(driver.findElements(CARD).isEmpty(), "Danh mục có sản phẩm nhưng không hiển thị thẻ nào");
        }
    }

    @Test
    @DisplayName("FIL-04: Lọc giá tối thiểu")
    void filterMinPrice() {
        open("/products");
        wait.until(ExpectedConditions.presenceOfElementLocated(CARD));
        List<Long> all = prices();
        Assumptions.assumeTrue(all.size() >= 2, "Cần ít nhất 2 sản phẩm");
        Collections.sort(all);
        long min = all.get(all.size() / 2);
        open("/products?min=" + min);
        wait.until(ExpectedConditions.presenceOfElementLocated(CARD));
        List<Long> filtered = prices();
        assertFalse(filtered.isEmpty());
        for (long p : filtered) assertTrue(p >= min, "Có sản phẩm giá " + p + " thấp hơn mức tối thiểu " + min);
    }

    @Test
    @DisplayName("FIL-05: Lọc giá tối đa")
    void filterMaxPrice() {
        open("/products");
        wait.until(ExpectedConditions.presenceOfElementLocated(CARD));
        List<Long> all = prices();
        Assumptions.assumeTrue(all.size() >= 2, "Cần ít nhất 2 sản phẩm");
        Collections.sort(all);
        long max = all.get(all.size() / 2);
        open("/products?max=" + max);
        wait.until(ExpectedConditions.presenceOfElementLocated(CARD));
        List<Long> filtered = prices();
        assertFalse(filtered.isEmpty());
        for (long p : filtered) assertTrue(p <= max, "Có sản phẩm giá " + p + " cao hơn mức tối đa " + max);
    }

    @Test
    @DisplayName("FIL-06: Giá tối thiểu quá cao thì không có sản phẩm")
    void filterPriceTooHigh() {
        open("/products?min=999999999999");
        assertEquals(0, driver.findElements(CARD).size());
    }

    @Test
    @DisplayName("FIL-07: Tìm kiếm không phân biệt hoa thường")
    void searchIgnoresCase() {
        open("/products?q=nami");
        wait.until(ExpectedConditions.presenceOfElementLocated(CARD));
        for (WebElement card : driver.findElements(CARD)) {
            assertTrue(text(card.findElement(By.cssSelector("h3"))).toLowerCase().contains("nami"));
        }
    }

    @Test
    @DisplayName("FIL-08: Ký tự đặc biệt trong từ khóa không gây lỗi hay chạy script")
    void searchSpecialCharacters() {
        String q = URLEncoder.encode("<script>alert(1)</script>", StandardCharsets.UTF_8);
        open("/products?q=" + q);
        wait.until(ExpectedConditions.presenceOfElementLocated(By.tagName("h1")));
        assertEquals(0, driver.findElements(CARD).size());
        assertThrows(NoAlertPresentException.class, () -> driver.switchTo().alert());
    }

    @Test
    @DisplayName("FIL-09: Giá ở trang chi tiết khớp giá ở danh sách")
    void detailPriceMatchesListPrice() {
        open("/products");
        WebElement first = wait.until(ExpectedConditions.presenceOfElementLocated(CARD));
        long listPrice = digits(text(first.findElement(By.cssSelector(".product-price"))));
        jsClick(first.findElement(By.cssSelector("h3 a")));
        wait.until(ExpectedConditions.urlContains("/product?id="));
        long detailPrice = digits(text(wait.until(ExpectedConditions.presenceOfElementLocated(By.cssSelector(".detail-price")))));
        assertEquals(listPrice, detailPrice);
    }

    @Test
    @DisplayName("FIL-10: Trang chi tiết hiển thị danh mục và tồn kho")
    void detailShowsCategoryAndStock() {
        open("/products");
        WebElement first = wait.until(ExpectedConditions.presenceOfElementLocated(CARD));
        jsClick(first.findElement(By.cssSelector("h3 a")));
        wait.until(ExpectedConditions.urlContains("/product?id="));
        String stock = text(wait.until(ExpectedConditions.presenceOfElementLocated(By.cssSelector("p.stock-label"))));
        assertTrue(stock.contains("sản phẩm"), "Nhãn tồn kho: " + stock);
        assertFalse(text(driver.findElement(By.cssSelector("p.eyebrow"))).isEmpty(), "Phải có tên danh mục");
    }
}
