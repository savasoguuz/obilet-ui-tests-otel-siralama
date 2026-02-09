package tests;

import base.BaseTest;
import org.testng.Assert;
import org.testng.annotations.Test;
import pages.HomePage;
import pages.HotelSearchPage;

public class HotelFilterAndSortTest extends BaseTest {

    @Test
    public void testHotelFilterAndSort() throws InterruptedException {
        HomePage homePage = new HomePage(driver);
        HotelSearchPage hotelPage = new HotelSearchPage(driver);

        // 1. Ana sayfaya git ve Otel sekmesine tıkla
        homePage.clickHotelTab();

        // 2. "İstanbul" araması yap
        hotelPage.searchForHotel("İstanbul");

        // 3. "Yarım Pansiyon" filtresini seç (Scroll yaparak bulur)
        hotelPage.filterByHalfBoard();

        // 4. Filtrelemenin çalıştığını doğrula
        Assert.assertTrue(hotelPage.isHalfBoardFiltered(), "Filtreleme hatası!");

        // 5. Fiyatları "Düşükten Yükseğe" sırala (Görsel olarak yavaşlatılmış)
        hotelPage.sortLowToHigh();

        // 6. Sıralamanın çalıştığını doğrula
        Assert.assertTrue(hotelPage.isPriceSortedAscending(), "Sıralama hatası!");
    }
}