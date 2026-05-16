package tests;

import config.TestConfig;
import data.TestData;
import io.restassured.response.ValidatableResponse;
import utils.TokenUtils;
import org.testng.annotations.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

public class ApiTests {


    @Test
    public void testGetSingleProduct() {
        given()
                .when()
                .get(TestConfig.FAKESTORE_URL + "/products/1")
                .then()
                .statusCode(200)
                .time(lessThan(3000L)) // BONUS: Verificare timp de răspuns
                .body("id", equalTo(1))
                .body("title", notNullValue())
                .body("price", greaterThan(0f));
    }


    @Test
    public void testGetAllProducts() {
        given()
                .when()
                .get(TestConfig.FAKESTORE_URL + "/products")
                .then()
                .statusCode(200)
                .time(lessThan(3000L))
                .body("size()", greaterThan(0)) // Lista nu este goală
                .body("[0].title", notNullValue())
                .body("[0].category", notNullValue())
                .body("[0].image", notNullValue());
    }


    @Test
    public void testPostProduct() {
        String reqBody = "{ \"title\": \"Test Product\", \"price\": 15.5, \"description\": \"Test desc\", \"image\": \"https://i.pravatar.cc\", \"category\": \"electronics\" }";

        given()
                .contentType("application/json")
                .body(reqBody)
                .when()
                .post(TestConfig.FAKESTORE_URL + "/products")
                .then()
                .statusCode(201) // <--- Aici am făcut modificarea
                .body("title", equalTo("Test Product"))
                .body("category", equalTo("electronics"));
    }


    @Test
    public void testGetProductsWithLimit() {
        int expectedLimit = 5;

        given()
                .queryParam("limit", expectedLimit)
                .when()
                .get(TestConfig.DUMMYJSON_URL + "/products")
                .then()
                .statusCode(200)
                .body("limit", equalTo(expectedLimit))
                .body("products.size()", equalTo(expectedLimit));
    }


    @Test
    public void testSearchProduct() {
        String searchQuery = "phone";

        given()
                .queryParam("q", searchQuery)
                .when()
                .get(TestConfig.DUMMYJSON_URL + "/products/search")
                .then()
                .statusCode(200)
                .body("products.size()", greaterThan(0))
                .body("products[0].title", notNullValue())
                .body("products[0].price", notNullValue());
    }


    @Test
    public void testHeaders() {
        String headerName = "Course-Name";
        String headerValue = "API Automation";

        given()
                .header(headerName, headerValue)
                .when()
                .get(TestConfig.HTTPBIN_URL + "/headers")
                .then()
                .statusCode(200)
                .body("headers." + headerName, equalTo(headerValue));
    }


    @Test
    public void testBasicAuth() {
        given()
                .auth().basic(TestData.HTTPBIN_USER, TestData.HTTPBIN_PASS)
                .when()
                .get(TestConfig.HTTPBIN_URL + "/basic-auth/" + TestData.HTTPBIN_USER + "/" + TestData.HTTPBIN_PASS)
                .then()
                .statusCode(200)
                .body("authenticated", equalTo(true));
    }


    @Test
    public void testBearerToken() {

        String token = TokenUtils.getBearerToken();

        given()
                .header("Authorization", "Bearer " + token)
                .when()
                .get(TestConfig.DUMMYJSON_URL + "/auth/me")
                .then()
                .statusCode(200)
                .body("username", notNullValue())
                .body("email", notNullValue());
    }



    @Test
    public void testNegative_InvalidEndpoint() {
        given()
                .when()
                .get(TestConfig.DUMMYJSON_URL + "/rutainexistenta")
                .then()
                .statusCode(404) // Endpoint invalid
                .body("message", notNullValue());
    }

    @Test
    public void testNegative_ProductNotFound() {
        given()
                .when()
                .get(TestConfig.DUMMYJSON_URL + "/products/999999")
                .then()
                .statusCode(404)
                .body("message", equalTo("Product with id '999999' not found"));
    }

    @Test
    public void testNegative_WrongPasswordLogin() {
        String invalidBody = "{ \"username\": \"" + TestData.DUMMY_USER + "\", \"password\": \"" + TestData.DUMMY_WRONG_PASS + "\" }";

        given()
                .contentType("application/json")
                .body(invalidBody)
                .when()
                .post(TestConfig.DUMMYJSON_URL + "/auth/login")
                .then()
                .statusCode(400)
                .body("message", equalTo("Invalid credentials"));
    }
}