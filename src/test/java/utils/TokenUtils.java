package utils;

import config.TestConfig;
import data.TestData;
import static io.restassured.RestAssured.given;

public class TokenUtils {


    public static String getBearerToken() {
        String requestBody = "{ \"username\": \"" + TestData.DUMMY_USER + "\", \"password\": \"" + TestData.DUMMY_PASS + "\" }";

        return given()
                .contentType("application/json")
                .body(requestBody)
                .when()
                .post(TestConfig.DUMMYJSON_URL + "/auth/login")
                .then()
                .statusCode(200)
                .extract().path("accessToken");
    }
}
