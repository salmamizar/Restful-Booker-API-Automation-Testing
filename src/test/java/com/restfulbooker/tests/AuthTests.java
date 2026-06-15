package com.restfulbooker.tests;

import com.restfulbooker.base.BaseTest;
import io.restassured.RestAssured;
import io.restassured.response.Response;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import static io.restassured.RestAssured.given;
import static org.testng.Assert.*;

public class AuthTests extends BaseTest {

//    @BeforeClass
//    public void setup() {
//        RestAssured.baseURI = "https://restful-booker.herokuapp.com";
//    }

    @Test(description = "Verify that valid credentials generate a token")
    public void validCredentials_shouldGenerateToken() {
        String requestBody = """
                {
                    "username" : "admin",
                    "password" : "password123"
                }
                """;
        Response response =
                given()
                        .contentType("application/json")
                        .body(requestBody)
                        .when()
                        .post("/auth")
                        .then()
                        .statusCode(200)
                        .extract()
                        .response();
        String token = response.jsonPath().getString("token");
        String reason = response.jsonPath().getString("reason");
        assertNotNull(token, "Token should not be null");
        assertFalse(token.isEmpty(), "Token should not be empty");
        assertNull(reason, "Reason should be null for successful authentication");
        System.out.println("Generated Token: " + token);
    }


    @DataProvider(name = "invalidCredentials")
    public Object[][] invalidCredentials() {
        return new Object[][]{
                {"TC-AUTH-02", "Login with wrong password", "{\"username\":\"admin\",\"password\":\"wrongpass\"}"},
                {"TC-AUTH-03", "Login with empty username", "{\"username\":\"\",\"password\":\"password123\"}"},
                {"TC-AUTH-04", "Login with missing username field", "{\"password\":\"password123\"}"}


        };
    }

    @Test(dataProvider = "invalidCredentials",
            description = "TC-AUTH-02 to TC-AUTH-04: Invalid auth cases should return Bad credentials")

    public void invalidAuthCasesShouldReturnBadCredentials(
            String TcId,
            String scenario,
            String requestBody
    ) {

        Response response =
                given()
                        .contentType("application/json")
                        .body(requestBody)
                        .when()
                        .post("/auth")
                        .then()
                        .statusCode(200)
                        .extract()
                        .response();
        String reason = response.jsonPath().getString("reason");
        String token = response.jsonPath().getString("token");

        assertEquals(reason, "Bad credentials", "Reason should be 'Bad credentials' for invalid auth cases");
        assertNull(token, TcId + " - Token should be null for invalid auth cases");

    }

    @Test(description ="TC-AUTH-05: Login with empty body should not generate token")
    public void emptyBodyShouldNotGenerateToken() {
        String requestBody = "{}";
        Response response =
                given()
                        .contentType("application/json")
                        .body(requestBody)
                        .when()
                        .post("/auth")
                        .then()
                        .extract()
                        .response();
        int statusCode = response.getStatusCode();
        assertTrue(statusCode == 200 || statusCode == 400, "Expect Status code 200 or 400 for empty body but got" + statusCode);
        String token = response.jsonPath().getString("token");
        assertNull(token, "Token should be null for empty body");

    }
}


