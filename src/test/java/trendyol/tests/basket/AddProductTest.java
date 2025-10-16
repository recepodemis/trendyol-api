package trendyol.tests.basket;

import com.trendyol.clients.BasketClient;
import com.trendyol.models.request.basket.BasketPostRequest;
import com.trendyol.models.response.ErrorResponse;
import com.trendyol.models.response.basket.BasketResponse;
import com.trendyol.utils.TestData;
import io.qameta.allure.*;
import io.restassured.response.Response;
import org.junit.jupiter.api.*;
import trendyol.base.BaseTest;

import java.util.Arrays;
import java.util.List;

import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static org.junit.jupiter.api.Assertions.assertEquals;

@Epic("Basket Management")
@Feature("Add Products to Basket")
@TestMethodOrder(MethodOrderer.DisplayName.class)
@TestInstance(TestInstance.Lifecycle.PER_METHOD)
class AddProductTest extends BaseTest {

    @Test
    @DisplayName("Add valid products to basket")
    @Story("Add valid products to basket")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Tests adding multiple valid products to the basket and validates a successful response.")
    void postProducts() {
        Allure.step("Test: Add valid products to basket");
        List<BasketPostRequest> products = Arrays.asList(TestData.validProduct1(), TestData.validProduct2());
        BasketClient basketClient = new BasketClient();

        Allure.step("Send POST request to add products to basket");
        Response response = basketClient.addProducts(token, products);

        Allure.step("Validate response schema");
        response.then().statusCode(201)
                .assertThat().body(matchesJsonSchemaInClasspath("schemas/basket/postResponse/products-added-success.json"));

        Allure.step("Parse response to BasketResponse object");
        BasketResponse basketResponse = response.as(BasketResponse.class);

        Allure.step("Validate response content");
        assertEquals("success", basketResponse.getStatus(), "Basket status mismatch");
        assertEquals("Products added to the basket successfully", basketResponse.getMessage(), "Basket message mismatch");

    }

    @Test
    @DisplayName("Add invalid product to basket")
    @Story("Add invalid product to basket")
    @Severity(SeverityLevel.NORMAL)
    @Description("Tests adding an invalid product and verifies that a proper validation error is returned.")
    void postInvalidProduct() {
        Allure.step("Test: Add invalid product to basket");

        List<BasketPostRequest> invalidProduct = Arrays.asList(TestData.invalidProduct());
        BasketClient basketClient = new BasketClient();

        Allure.step("Send POST request to add invalid product to basket");
        Response response = basketClient.addProducts(token, invalidProduct);

        Allure.step("Validate error response schema");
        response.then().statusCode(400)
                .assertThat()
                .body(matchesJsonSchemaInClasspath("schemas/basket/postResponse/invalid-product-id-error.json"));

        ErrorResponse errorResponse = response.as(ErrorResponse.class);
        String message = errorResponse.getErrors().getFirst().getMessage();

        Allure.step("Validate error message");
        assertEquals("invalid productId parameter, productId: " + TestData.invalidProduct().getProductId(), message);
    }

    @Test
    @DisplayName("Add product exceeding max basket size")
    @Story("Add product exceeding max basket size")
    @Severity(SeverityLevel.MINOR)
    @Description("Tests adding products exceeding the maximum allowed basket size.")
    void postMaxSizeExceedProduct() {
        Allure.step("Test: Add product exceeding max basket size");

        List<BasketPostRequest> maxSizeExceedProduct = Arrays.asList(TestData.maxSizedExceedProduct());
        BasketClient basketClient = new BasketClient();

        Allure.step("Send POST request with oversized product");
        Response response = basketClient.addProducts(token, maxSizeExceedProduct);

        Allure.step("Validate error response schema");
        response.then().statusCode(400)
                .assertThat()
                .body(matchesJsonSchemaInClasspath("schemas/basket/postResponse/invalid-basket-size-error.json"));

        ErrorResponse errorResponse = response.as(ErrorResponse.class);
        String message = errorResponse.getErrors().getFirst().getMessage();

        Allure.step("Validate max basket size error message");
        assertEquals("invalid product size, max-size: 10", message);
    }

}
