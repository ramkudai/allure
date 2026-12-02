package com.example.qashop;

import com.microsoft.playwright.*;
import com.microsoft.playwright.options.AriaRole;
import io.qameta.allure.Allure;
import io.qameta.allure.Description;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.Story;
import io.qameta.allure.SeverityLevel;
import org.junit.jupiter.api.*;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;

import java.io.ByteArrayInputStream;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@Feature("QA-Shop — корзина и оформление заказа")
class ShopUiTest {

    @LocalServerPort
    private int port;

    private Playwright playwright;
    private Browser browser;
    private BrowserContext context;
    private Page page;

    
@BeforeAll
void launchBrowser() {
    playwright = Playwright.create();

    String browserName = System.getProperty(
        "browser",
        "chromium"
    ).toLowerCase();

    BrowserType browserType = switch (browserName) {
        case "chromium" -> playwright.chromium();
        case "firefox" -> playwright.firefox();
        case "webkit" -> playwright.webkit();
        default -> throw new IllegalArgumentException(
            "Unsupported browser: " + browserName
        );
    };

    browser = browserType.launch(
        new BrowserType.LaunchOptions()
            .setHeadless(false)
    );

    System.out.println(
        "Running tests in browser: " + browserName
    );
}

    @BeforeEach
    void openApplication() {
        context = browser.newContext();
        page = context.newPage();
        page.navigate("http://localhost:" + port);
    }

    @AfterEach
    void attachScreenshotAndCloseContext() {
        if (page != null) {
            try {
                byte[] screenshot = page.screenshot();
                Allure.addAttachment(
                        "Скриншот страницы после теста",
                        "image/png",
                        new ByteArrayInputStream(screenshot),
                        ".png"
                );
            } catch (Exception ignored) {
                // Если браузер уже закрылся, завершаем очистку контекста.
            }
        }
        if (context != null) {
            context.close();
        }
    }

    @AfterAll
    void closeBrowser() {
        if (browser != null) browser.close();
        if (playwright != null) playwright.close();
    }

    @Test
    @Story("Каталог товаров")
    @Severity(SeverityLevel.NORMAL)
    @Description("Проверяет, что каталог загружается и содержит три товара.")
    void productCatalogShouldBeDisplayed() {
        Allure.step("Открыть главную страницу магазина");
        assertThat(page).hasTitle("QA-Shop — учебный магазин");

        Allure.step("Проверить наличие товаров в каталоге");
        assertThat(page.locator(".product")).hasCount(3);
        assertThat(page.getByText("Wireless Mouse")).isVisible();
        assertThat(page.getByText("Mechanical Keyboard")).isVisible();
    }

    @Test
    @Story("Добавление товара в корзину")
    @Severity(SeverityLevel.NORMAL)
    @Description("Проверяет добавление товара и обновление счётчика корзины.")
    void shouldAddProductToCart() {
        Allure.step("Добавить Wireless Mouse в корзину");
        page.locator(".product").filter(
                new Locator.FilterOptions().setHasText("Wireless Mouse")
        ).getByRole(AriaRole.BUTTON).click();

        Allure.step("Проверить содержимое корзины");
        assertThat(page.locator("#cart-count")).hasText("1");
        assertThat(page.locator("#cart")).containsText("Wireless Mouse");
        assertThat(page.locator("#total")).hasText("4 500");
    }

    @Test
    @Story("Удаление товара из корзины")
    @Severity(SeverityLevel.NORMAL)
    @Description("Проверяет удаление ранее добавленного товара.")
    void shouldRemoveProductFromCart() {
        page.locator(".product").filter(
                new Locator.FilterOptions().setHasText("USB-C Hub")
        ).getByRole(AriaRole.BUTTON).click();

        Allure.step("Удалить товар из корзины");
        page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Удалить")).click();

        Allure.step("Проверить пустую корзину");
        assertThat(page.locator("#cart-count")).hasText("0");
        assertThat(page.locator("#cart")).containsText("Корзина пуста");
        assertThat(page.locator("#checkout")).isDisabled();
    }

    @Test
    @Story("Валидация оформления заказа")
    @Severity(SeverityLevel.NORMAL)
    @Description("Проверяет, что заказ нельзя оформить без имени покупателя.")
    void checkoutShouldRequireCustomerName() {
        page.locator(".product").first().getByRole(AriaRole.BUTTON).click();

        Allure.step("Нажать кнопку оформления без имени");
        page.locator("#checkout").click();

        Allure.step("Проверить сообщение валидации");
        assertThat(page.locator("#message")).hasText("Введите имя покупателя");
        assertThat(page.locator("#cart-count")).hasText("1");
    }

    @Test
    @Story("Успешное оформление заказа")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Проверяет успешное оформление заказа и очистку корзины.")
    void shouldCompleteOrder() {
        page.locator(".product").filter(
                new Locator.FilterOptions().setHasText("Mechanical Keyboard")
        ).getByRole(AriaRole.BUTTON).click();

        Allure.step("Заполнить имя покупателя");
        page.locator("#customer-name").fill("Test Customer");

        Allure.step("Оформить заказ");
        page.locator("#checkout").click();

        Allure.step("Проверить подтверждение заказа");
        assertThat(page.locator("#message")).containsText("Заказ №1001 оформлен");
        assertThat(page.locator("#cart-count")).hasText("0");
    }
}
