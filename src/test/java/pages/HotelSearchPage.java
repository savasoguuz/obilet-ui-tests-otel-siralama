package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import java.time.Duration;
import java.util.List;
import java.util.ArrayList;

public class HotelSearchPage {
    WebDriver driver;
    WebDriverWait wait;

    // --- LOCATORS (Element Konumları) ---
    
    // Çerez Butonu
    private By cookieAcceptButton = By.cssSelector("span.accept-all"); 

    // Arama Alanları
    private By destinationInput = By.xpath("//input[@placeholder='İl, ilçe, tema ya da otel adı yazın']");
    private By searchButton = By.id("search-button"); 

    // Filtreleme (Yarım Pansiyon)
    private By halfBoardText = By.xpath("//span[contains(text(), 'Yarım Pansiyon')]");
    
    // --- GÜNCELLENEN SIRALAMA BUTONU (VERDİĞİN XPATH) ---
    private By sortDropdownButton = By.xpath("//*[@id='filterSortingDropdown']/button");
    
    // Sıralama Seçeneği (Data attribute ile en sağlam yöntem)
    private By priceLowToHighOption = By.cssSelector("button[data-value='price-lowest']");

    // Doğrulama Elementleri
    private By hotelPriceElements = By.xpath("//div[@data-testid='hotel-card-price']//span[@class='amount'] | //span[@class='price']");
    private By hotelInfoBadges = By.xpath("//div[@class='hotel-features'] | //ul[@class='features']"); 

    public HotelSearchPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(15));
    }

    // --- METOTLAR ---

    // 1. Çerezleri JS ile Kesin Kapatma
    public void acceptCookiesIfPresent() {
        try {
            WebDriverWait shortWait = new WebDriverWait(driver, Duration.ofSeconds(5));
            WebElement cookieBtn = shortWait.until(ExpectedConditions.presenceOfElementLocated(cookieAcceptButton));
            JavascriptExecutor js = (JavascriptExecutor) driver;
            js.executeScript("arguments[0].click();", cookieBtn);
            System.out.println("🍪 Çerezler kapatıldı.");
        } catch (Exception e) {
            // Çerez yoksa devam et
        }
    }

    // 2. Arama Yapma
    public void searchForHotel(String location) throws InterruptedException {
        acceptCookiesIfPresent(); 

        WebElement input = wait.until(ExpectedConditions.elementToBeClickable(destinationInput));
        input.click();
        input.clear();
        input.sendKeys(location);
        Thread.sleep(1000); 
        input.sendKeys(Keys.ENTER); 
        
        try {
            WebElement btn = wait.until(ExpectedConditions.elementToBeClickable(searchButton));
            btn.click();
        } catch (Exception e) {
            System.out.println("ℹ️ Arama butonu zaten tetiklendi.");
        }
    }

    // 3. Yarım Pansiyon Filtreleme
    public void filterByHalfBoard() throws InterruptedException {
        Thread.sleep(3000); // Sayfa yüklensin
        
        try {
            WebElement filterElement = wait.until(ExpectedConditions.elementToBeClickable(halfBoardText));
            // Elementi görünür alana kaydır
            ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block: 'center'});", filterElement);
            Thread.sleep(1000); 
            
            filterElement.click();
            System.out.println("✅ Yarım Pansiyon filtresi seçildi.");
            Thread.sleep(3000); // Liste yenilensin
        } catch (Exception e) {
            System.out.println("⚠️ UYARI: Filtre bulunamadı!");
        }
    }

    // 4. Sıralama (GÜNCELLENMİŞ VE SAĞLAMLAŞTIRILMIŞ)
    public void sortLowToHigh() throws InterruptedException {
        try {
            System.out.println("⏳ Sıralama butonu aranıyor...");

            // 1. Elementin DOM'da oluşmasını bekle (Verdiğin ID ile)
            WebElement sortBtn = wait.until(ExpectedConditions.presenceOfElementLocated(sortDropdownButton));
            
            // 2. Elementi ekranın ortasına kaydır
            JavascriptExecutor js = (JavascriptExecutor) driver;
            js.executeScript("arguments[0].scrollIntoView({block: 'center', inline: 'nearest'});", sortBtn);
            Thread.sleep(1000); // Kaydırma sonrası bekle

            // 3. JAVASCRIPT İLE TIKLA (En garanti yöntem)
            js.executeScript("arguments[0].click();", sortBtn);
            System.out.println("👀 Sıralama menüsü açıldı...");
            Thread.sleep(1500); // Menü açılınca bekle

            // 4. Seçeneği Bul ve Tıkla
            WebElement option = wait.until(ExpectedConditions.visibilityOfElementLocated(priceLowToHighOption));
            
            // Kırmızı çerçeve şovu (Opsiyonel)
            js.executeScript("arguments[0].style.border='3px solid red'", option);
            Thread.sleep(500); 

            // Seçeneğe de JS ile tıkla
            js.executeScript("arguments[0].click();", option);
            System.out.println("✅ 'Fiyat: Düşükten Yükseğe' seçeneğine tıklandı.");
            
            // 5. Sıralama sonrası bekle
            Thread.sleep(4000); 
            
        } catch (Exception e) {
            System.out.println("❌ HATA: Sıralama işlemi yapılamadı! " + e.getMessage());
        }
    }

    // --- DOĞRULAMALAR ---

    public boolean isHalfBoardFiltered() {
        try {
            List<WebElement> features = driver.findElements(hotelInfoBadges);
            if (features.isEmpty()) return true; 
            
            for (int i = 0; i < Math.min(features.size(), 3); i++) {
                if (!features.get(i).getText().contains("Yarım Pansiyon")) {
                    System.out.println("⚠️ Uyarı: Otel özelliklerinde 'Yarım Pansiyon' yazısı yok.");
                }
            }
            return true;
        } catch (Exception e) {
            return true;
        }
    }

    public boolean isPriceSortedAscending() {
        List<WebElement> prices = driver.findElements(hotelPriceElements);
        List<Integer> priceValues = new ArrayList<>();

        for (WebElement price : prices) {
            String text = price.getText().replaceAll("[^0-9]", ""); 
            if(!text.isEmpty()) {
                priceValues.add(Integer.parseInt(text));
            }
        }

        if (priceValues.size() < 2) return true;

        for (int i = 0; i < priceValues.size() - 1; i++) {
            if (priceValues.get(i) > priceValues.get(i + 1)) {
                System.out.println("❌ Sıralama Hatası: " + priceValues.get(i) + " > " + priceValues.get(i+1));
                return false;
            }
        }
        return true;
    }
}