package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class HomePage {
    WebDriver driver;

    // Locator: "Otel" sekmesi
    private By hotelTab = By.xpath("//a[contains(@href, '/otel') or contains(text(), 'Otel')]");

    public HomePage(WebDriver driver) {
        this.driver = driver;
    }

    public void clickHotelTab() {
        driver.findElement(hotelTab).click();
    }
}