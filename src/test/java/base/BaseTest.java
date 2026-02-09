package base;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import java.time.Duration;

public class BaseTest {
    protected WebDriver driver;
    protected WebDriverWait wait;

    @BeforeMethod
    public void setUp() {
        // 1. Tarayıcı Ayarları (Pop-up Engelleyici)
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--disable-notifications"); // Bildirim izni istemesin
        options.addArguments("--disable-popup-blocking");
        options.addArguments("--disable-geolocation"); // Konum istemesin
        options.addArguments("--start-maximized"); // Tam ekran

        driver = new ChromeDriver(options);
        
        // 2. Bekleme Süreleri
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
        wait = new WebDriverWait(driver, Duration.ofSeconds(15));
        
        // 3. Siteye Git
        driver.get("https://www.obilet.com/");
    }

    @AfterMethod
    public void tearDown() {
        if (driver != null) {
            // Test bitince tarayıcıyı kapat (Hata ayıklamak istersen burayı yorum satırı yapabilirsin)
            driver.quit();
        }
    }
}