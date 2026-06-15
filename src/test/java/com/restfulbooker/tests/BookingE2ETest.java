package com.restfulbooker.tests;

import com.restfulbooker.base.BaseTest;
import io.restassured.RestAssured;
import io.restassured.response.Response;
import org.testng.annotations.Test;

import static io.restassured.RestAssured.given;
import static org.testng.Assert.*;

public class BookingE2ETest extends BaseTest {
    int bookingId;
    String token;

    @Test
    public void CreatToken() {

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
        token = response.jsonPath().get("token");
        assertNotNull(token, "Token should not be null");
        assertFalse(token.isEmpty(), "Token should not be empty");
        System.out.println("Created Token: " + token);

    }


    @Test(dependsOnMethods = "CreatToken")
    public void CreateBooking() {
        // Test implementation for creating a booking
        String requestBody = """
                {
                    "firstname" : "Manta",
                    "lastname" : "Doe",
                    "totalprice" : 150,
                    "depositpaid" : true,
                    "bookingdates" : {
                        "checkin" : "2023-01-01",
                        "checkout" : "2023-01-10"
                    },
                    "additionalneeds" : "Breakfast"
                }""";

        Response response =
                given()
                        .contentType("application/json")
                        .body(requestBody)
                        .when()
                        .post("/booking")
                        .then()
                        .statusCode(200)
                        .extract()
                        .response();
        bookingId = response.jsonPath().getInt("bookingid");
        assertTrue(bookingId > 0);
        System.out.println("Created Booking ID: " + bookingId);
        assertEquals(response.jsonPath().getString("booking.firstname"), "Manta");
        assertEquals(response.jsonPath().getString("booking.lastname"), "Doe");
        assertEquals(response.jsonPath().getInt("booking.totalprice"), 150);
        assertTrue(response.jsonPath().getBoolean("booking.depositpaid"));
        assertEquals(response.jsonPath().getString("booking.bookingdates.checkin"), "2023-01-01");
        assertEquals(response.jsonPath().getString("booking.bookingdates.checkout"), "2023-01-10");
        assertEquals(response.jsonPath().getString("booking.additionalneeds"), "Breakfast");


    }


    @Test(dependsOnMethods = "CreateBooking")
    public void getCreatedBooking() {

        Response response =
                given()
                        .accept("application/json")
                        .when()
                        .get("/booking/" + bookingId)
                        .then()
                        .statusCode(200)
                        .extract()
                        .response();

        assertEquals(response.jsonPath().getString("firstname"), "Manta");
        assertEquals(response.jsonPath().getString("lastname"), "Doe");
        assertEquals(response.jsonPath().getInt("totalprice"), 150);
        assertTrue(response.jsonPath().getBoolean("depositpaid"));
        assertEquals(response.jsonPath().getString("bookingdates.checkin"), "2023-01-01");
        assertEquals(response.jsonPath().getString("bookingdates.checkout"), "2023-01-10");
        assertEquals(response.jsonPath().getString("additionalneeds"), "Breakfast");

        System.out.println("Retrieved Booking ID successfully: " + bookingId);
    }


    @Test(dependsOnMethods = "getCreatedBooking")
    public void updateBooking() {
        String requestBody = """
                {
                    "firstname" : "UpdatedManta",
                    "lastname" : "UpdatedDoe",
                    "totalprice" : 500,
                    "depositpaid" : false,
                    "bookingdates" : {
                        "checkin" : "2024-01-01",
                        "checkout" : "2024-01-15"
                    },
                    "additionalneeds" : "Lunch"
                }
                """;
        Response response =
                given()
                        .contentType("application/json")
                        .header("Cookie", "token=" + token)
                        .body(requestBody)
                        .when()
                        .put("/booking/" + bookingId)
                        .then()
                        .statusCode(200)
                        .extract()
                        .response();
        assertEquals(response.jsonPath().getString("firstname"), "UpdatedManta");
        assertEquals(response.jsonPath().getString("lastname"), "UpdatedDoe");
        assertEquals(response.jsonPath().getInt("totalprice"), 500);
        assertFalse(response.jsonPath().getBoolean("depositpaid"));
        assertEquals(response.jsonPath().getString("bookingdates.checkin"), "2024-01-01");
        assertEquals(response.jsonPath().getString("bookingdates.checkout"), "2024-01-15");
        assertEquals(response.jsonPath().getString("additionalneeds"), "Lunch");
        System.out.println("Updated Booking  " + bookingId + " successfully: ");
    }


    @Test(dependsOnMethods = "updateBooking")
    public void verifyUpdatedBooking() {
        Response response =
                given()
                        .accept("application/json")
                        .when()
                        .get("/booking/" + bookingId)
                        .then()
                        .statusCode(200)
                        .extract()
                        .response();
        assertEquals(response.jsonPath().getString("firstname"), "UpdatedManta");
        assertEquals(response.jsonPath().getString("lastname"), "UpdatedDoe");
        assertEquals(response.jsonPath().getInt("totalprice"), 500);
        assertFalse(response.jsonPath().getBoolean("depositpaid"));
        assertEquals(response.jsonPath().getString("bookingdates.checkin"), "2024-01-01");
        assertEquals(response.jsonPath().getString("bookingdates.checkout"), "2024-01-15");
        assertEquals(response.jsonPath().getString("additionalneeds"), "Lunch");
        System.out.println("Verified Updated Booking successfully: ");
    }

    @Test(dependsOnMethods = "verifyUpdatedBooking")
    public void partiallyUpdateBooking() {
        String requestBody = """
                {
                    "firstname" : "partially updated Manta",
                    "lastname" : "partially updated Doe"
                }
                """;
        Response response =
                given()

                        .contentType("application/json")
                        .header("Cookie", "token=" + token)
                        .body(requestBody)
                        .when()
                        .patch("/booking/" + bookingId)
                        .then()
                        .statusCode(200)
                        .extract()
                        .response();
        assertEquals(response.jsonPath().getString("firstname"), "partially updated Manta");
        assertEquals(response.jsonPath().getString("lastname"), "partially updated Doe");
        assertEquals(response.jsonPath().getInt("totalprice"), 500);
        System.out.println("Partially Updated Booking  " + bookingId + " successfully: ");
    }

    @Test(dependsOnMethods = "partiallyUpdateBooking")
    public void verifyPartiallyUpdatedBooking() {
        Response response =
                given()
                        .accept("application/json")
                        .when()
                        .get("/booking/" + bookingId)
                        .then()
                        .statusCode(200)
                        .extract()
                        .response();
        assertEquals(response.jsonPath().getString("firstname"), "partially updated Manta");
        assertEquals(response.jsonPath().getString("lastname"), "partially updated Doe");
        assertEquals(response.jsonPath().getInt("totalprice"), 500);
        System.out.println("Verified Updated Booking successfully: ");
    }

    @Test(dependsOnMethods = "verifyPartiallyUpdatedBooking")
    public void deleteBooking() {
        given()
                .header("Cookie", "token=" + token)
                .when()
                .delete("/booking/" + bookingId)
                .then()
                .statusCode(201)
                .extract()
                .response();
        System.out.println("Deleted Booking " + bookingId + " successfully");
    }


    @Test(dependsOnMethods = "deleteBooking")
    public void verifyDeletedBooking() {
        given()
                .accept("application/json")
                .when()
                .get("/booking/" + bookingId)
                .then()
                .statusCode(404);
        System.out.println("Verified Booking " + bookingId + " is deleted successfully");
    }
}
