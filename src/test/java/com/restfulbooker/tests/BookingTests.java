package com.restfulbooker.tests;

import com.restfulbooker.base.BaseTest;
import io.restassured.RestAssured;
import io.restassured.response.Response;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import java.util.List;
import java.util.Map;

import static io.restassured.RestAssured.given;
import static org.testng.Assert.*;

public class BookingTests extends BaseTest {

    private String token;

    private static final String FIRSTNAME = "Salma";
    private static final String LASTNAME = "Mizar";
    private static final int TOTAL_PRICE = 150;
    private static final String CHECKIN = "2026-07-01";
    private static final String CHECKOUT = "2026-07-05";
    private static final String ADDITIONAL_NEEDS = "Breakfast";

    @BeforeClass
    public void setup() {

//        RestAssured.baseURI = "https://restful-booker.herokuapp.com";

        String authBody = """
                {
                    "username":"admin",
                    "password":"password123"
                }
                """;

        Response response =
                given()
                        .contentType("application/json")
                        .body(authBody)
                        .when()
                        .post("/auth");

        token = response.jsonPath().getString("token");

        assertNotNull(token, "Token should be generated in setup");
        assertFalse(token.isBlank(), "Token should not be blank");
    }

    private String validBookingPayload() {
        return """
                {
                    "firstname":"%s",
                    "lastname":"%s",
                    "totalprice":%d,
                    "depositpaid":true,
                    "bookingdates":{
                        "checkin":"%s",
                        "checkout":"%s"
                    },
                    "additionalneeds":"%s"
                }
                """.formatted(FIRSTNAME, LASTNAME, TOTAL_PRICE, CHECKIN, CHECKOUT, ADDITIONAL_NEEDS);
    }

    private String validUpdatePayload() {
        return """
                {
                    "firstname":"UpdatedSalma",
                    "lastname":"UpdatedMizar",
                    "totalprice":500,
                    "depositpaid":false,
                    "bookingdates":{
                        "checkin":"2026-08-01",
                        "checkout":"2026-08-10"
                    },
                    "additionalneeds":"Lunch"
                }
                """;
    }

    private String patchPayload() {
        return """
                {
                    "firstname":"PatchedSalma"
                }
                """;
    }

    private int createBooking() {

        Response response =
                given()
                        .contentType("application/json")
                        .accept("application/json")
                        .body(validBookingPayload())
                        .when()
                        .post("/booking");

        assertEquals(response.getStatusCode(), 200, "Booking creation setup should return 200");

        int bookingId = response.jsonPath().getInt("bookingid");
        assertTrue(bookingId > 0, "Generated bookingId should be greater than zero");

        return bookingId;
    }

    @Test(description = "TC-BOOK-01: Create booking with valid data should return bookingId")
    public void createBooking_shouldReturnBookingId() {

        Response response =
                given()
                        .contentType("application/json")
                        .accept("application/json")
                        .body(validBookingPayload())
                        .when()
                        .post("/booking");

        assertEquals(response.getStatusCode(), 200);
        assertTrue(response.jsonPath().getInt("bookingid") > 0);

        assertEquals(response.jsonPath().getString("booking.firstname"), FIRSTNAME);
        assertEquals(response.jsonPath().getString("booking.lastname"), LASTNAME);
        assertEquals(response.jsonPath().getInt("booking.totalprice"), TOTAL_PRICE);
        assertTrue(response.jsonPath().getBoolean("booking.depositpaid"));
        assertEquals(response.jsonPath().getString("booking.bookingdates.checkin"), CHECKIN);
        assertEquals(response.jsonPath().getString("booking.bookingdates.checkout"), CHECKOUT);
        assertEquals(response.jsonPath().getString("booking.additionalneeds"), ADDITIONAL_NEEDS);
    }

    @Test(description = "TC-GET-01: Get all bookings should return non-empty list of booking IDs")
    public void getAllBookings_shouldReturnList() {

        Response response =
                given()
                        .accept("application/json")
                        .when()
                        .get("/booking");

        assertEquals(response.getStatusCode(), 200);

        List<Map<String, Object>> bookings = response.jsonPath().getList("$");

        assertNotNull(bookings, "Response should be a JSON array");
        assertFalse(bookings.isEmpty(), "Bookings list should not be empty");

        for (Map<String, Object> booking : bookings) {
            assertTrue(booking.containsKey("bookingid"), "Each item should contain bookingid");
        }
    }

    @Test(description = "TC-GET-02: Get booking by valid ID should return booking details")
    public void getBookingById_shouldReturnBookingDetails() {

        int bookingId = createBooking();

        Response response =
                given()
                        .accept("application/json")
                        .when()
                        .get("/booking/" + bookingId);

        assertEquals(response.getStatusCode(), 200);
        assertEquals(response.jsonPath().getString("firstname"), FIRSTNAME);
        assertEquals(response.jsonPath().getString("lastname"), LASTNAME);
        assertEquals(response.jsonPath().getInt("totalprice"), TOTAL_PRICE);
        assertTrue(response.jsonPath().getBoolean("depositpaid"));
        assertEquals(response.jsonPath().getString("bookingdates.checkin"), CHECKIN);
        assertEquals(response.jsonPath().getString("bookingdates.checkout"), CHECKOUT);
        assertEquals(response.jsonPath().getString("additionalneeds"), ADDITIONAL_NEEDS);
    }

    @Test(description = "TC-GET-06: Verify booking response schema contains all expected fields")
    public void getBookingResponseSchema_shouldBeValid() {

        int bookingId = createBooking();

        Response response =
                given()
                        .accept("application/json")
                        .when()
                        .get("/booking/" + bookingId);

        assertEquals(response.getStatusCode(), 200);

        assertNotNull(response.jsonPath().getString("firstname"));
        assertNotNull(response.jsonPath().getString("lastname"));
        assertNotNull(response.jsonPath().get("totalprice"));
        assertNotNull(response.jsonPath().get("depositpaid"));
        assertNotNull(response.jsonPath().get("bookingdates"));
        assertNotNull(response.jsonPath().getString("bookingdates.checkin"));
        assertNotNull(response.jsonPath().getString("bookingdates.checkout"));
    }

    @Test(description = "TC-FIL-01: Filter bookings by firstname should return valid response")
    public void filterBookingsByFirstname_shouldReturnBookingIds() {

        createBooking();

        Response response =
                given()
                        .accept("application/json")
                        .when()
                        .get("/booking?firstname=" + FIRSTNAME);

        assertEquals(response.getStatusCode(), 200);
        assertNotNull(response.jsonPath().getList("$"));
    }

    @Test(description = "TC-FIL-02: Filter bookings by lastname should return valid response")
    public void filterBookingsByLastname_shouldReturnBookingIds() {

        createBooking();

        Response response =
                given()
                        .accept("application/json")
                        .when()
                        .get("/booking?lastname=" + LASTNAME);

        assertEquals(response.getStatusCode(), 200);
        assertNotNull(response.jsonPath().getList("$"));
    }

    @Test(description = "TC-FIL-03: Filter bookings by checkin and checkout dates should return valid response")
    public void filterBookingsByDates_shouldReturnBookingIds() {

        createBooking();

        Response response =
                given()
                        .accept("application/json")
                        .when()
                        .get("/booking?checkin=" + CHECKIN + "&checkout=" + CHECKOUT);

        assertEquals(response.getStatusCode(), 200);
        assertNotNull(response.jsonPath().getList("$"));
    }

    @Test(description = "TC-PUT-01: Update booking with valid token should return updated data")
    public void updateBookingWithToken_shouldReturnUpdatedData() {

        int bookingId = createBooking();

        Response response =
                given()
                        .contentType("application/json")
                        .accept("application/json")
                        .header("Cookie", "token=" + token)
                        .body(validUpdatePayload())
                        .when()
                        .put("/booking/" + bookingId);

        assertEquals(response.getStatusCode(), 200);
        assertEquals(response.jsonPath().getString("firstname"), "UpdatedSalma");
        assertEquals(response.jsonPath().getString("lastname"), "UpdatedMizar");
        assertEquals(response.jsonPath().getInt("totalprice"), 500);
        assertFalse(response.jsonPath().getBoolean("depositpaid"));
        assertEquals(response.jsonPath().getString("bookingdates.checkin"), "2026-08-01");
        assertEquals(response.jsonPath().getString("bookingdates.checkout"), "2026-08-10");
        assertEquals(response.jsonPath().getString("additionalneeds"), "Lunch");
    }

    @Test(description = "TC-PATCH-01: Partial update with valid token should update selected field only")
    public void partialUpdateBookingWithToken_shouldReturnPatchedData() {

        int bookingId = createBooking();

        Response response =
                given()
                        .contentType("application/json")
                        .accept("application/json")
                        .header("Cookie", "token=" + token)
                        .body(patchPayload())
                        .when()
                        .patch("/booking/" + bookingId);

        assertEquals(response.getStatusCode(), 200);
        assertEquals(response.jsonPath().getString("firstname"), "PatchedSalma");

        assertEquals(response.jsonPath().getString("lastname"), LASTNAME);
        assertEquals(response.jsonPath().getInt("totalprice"), TOTAL_PRICE);
        assertTrue(response.jsonPath().getBoolean("depositpaid"));
        assertEquals(response.jsonPath().getString("bookingdates.checkin"), CHECKIN);
        assertEquals(response.jsonPath().getString("bookingdates.checkout"), CHECKOUT);
    }

    @Test(description = "TC-DEL-01: Delete booking with valid token should return 201")
    public void deleteBookingWithToken_shouldReturn201() {

        int bookingId = createBooking();

        Response response =
                given()
                        .header("Cookie", "token=" + token)
                        .when()
                        .delete("/booking/" + bookingId);

        assertEquals(response.getStatusCode(), 201);
    }

    @Test(description = "TC-GET-03: Get non-existing booking should return 404")
    public void getNonExistingBooking_shouldReturn404() {

        given()
                .accept("application/json")
                .when()
                .get("/booking/99999999")
                .then()
                .statusCode(404);
    }

    @Test(description = "TC-GET-04: Get booking with invalid ID format should return 404")
    public void getBookingWithInvalidId_shouldReturn404() {

        given()
                .accept("application/json")
                .when()
                .get("/booking/abc")
                .then()
                .statusCode(404);
    }

    @Test(description = "TC-BOOK-02: Create booking with missing firstname should fail")
    public void createBookingMissingFirstname_shouldFail() {

        String requestBody = """
                {
                    "lastname":"Mizar",
                    "totalprice":150,
                    "depositpaid":true,
                    "bookingdates":{
                        "checkin":"2026-07-01",
                        "checkout":"2026-07-05"
                    },
                    "additionalneeds":"Breakfast"
                }
                """;

        Response response =
                given()
                        .contentType("application/json")
                        .body(requestBody)
                        .when()
                        .post("/booking");

        assertTrue(
                response.getStatusCode() >= 400,
                "Expected error status code for missing firstname"
        );
    }

    @Test(description = "TC-BOOK-05: Create booking with invalid totalprice datatype should document behavior")
    public void createBookingWithInvalidTotalPrice_shouldDocumentBehavior() {

        String requestBody = """
                {
                    "firstname":"Salma",
                    "lastname":"Mizar",
                    "totalprice":"abc",
                    "depositpaid":true,
                    "bookingdates":{
                        "checkin":"2026-07-01",
                        "checkout":"2026-07-05"
                    },
                    "additionalneeds":"Breakfast"
                }
                """;

        Response response =
                given()
                        .contentType("application/json")
                        .body(requestBody)
                        .when()
                        .post("/booking");

        System.out.println("TC-BOOK-05 Actual status: " + response.getStatusCode());
        System.out.println("TC-BOOK-05 Actual response: " + response.asString());

        assertNotEquals(
                response.getStatusCode(),
                500,
                "API should not return server error for invalid totalprice datatype"
        );
    }

    @Test(description = "TC-BOOK-07: Create booking with checkin after checkout should document behavior")
    public void createBookingWithCheckinAfterCheckout_shouldDocumentBehavior() {

        String requestBody = """
                {
                    "firstname":"Salma",
                    "lastname":"Mizar",
                    "totalprice":150,
                    "depositpaid":true,
                    "bookingdates":{
                        "checkin":"2026-07-10",
                        "checkout":"2026-07-01"
                    },
                    "additionalneeds":"Breakfast"
                }
                """;

        Response response =
                given()
                        .contentType("application/json")
                        .body(requestBody)
                        .when()
                        .post("/booking");

        System.out.println("TC-BOOK-07 Actual status: " + response.getStatusCode());
        System.out.println("TC-BOOK-07 Actual response: " + response.asString());

        assertNotEquals(
                response.getStatusCode(),
                500,
                "API should not return server error for checkin after checkout"
        );
    }

    @Test(description = "TC-BOOK-10: Create booking with negative totalprice should document behavior")
    public void createBookingWithNegativeTotalPrice_shouldDocumentBehavior() {

        String requestBody = """
                {
                    "firstname":"Salma",
                    "lastname":"Mizar",
                    "totalprice":-100,
                    "depositpaid":true,
                    "bookingdates":{
                        "checkin":"2026-07-01",
                        "checkout":"2026-07-05"
                    },
                    "additionalneeds":"Breakfast"
                }
                """;

        Response response =
                given()
                        .contentType("application/json")
                        .body(requestBody)
                        .when()
                        .post("/booking");

        System.out.println("TC-BOOK-10 Actual status: " + response.getStatusCode());
        System.out.println("TC-BOOK-10 Actual response: " + response.asString());

        assertNotEquals(
                response.getStatusCode(),
                500,
                "API should not return server error for negative totalprice"
        );
    }

    @Test(description = "TC-PUT-02: Update booking without token should return 403")
    public void updateBookingWithoutToken_shouldReturn403() {

        int bookingId = createBooking();

        String requestBody = """
                {
                    "firstname":"Hacker",
                    "lastname":"User",
                    "totalprice":999,
                    "depositpaid":true,
                    "bookingdates":{
                        "checkin":"2026-07-01",
                        "checkout":"2026-07-05"
                    },
                    "additionalneeds":"NoAuth"
                }
                """;

        given()
                .contentType("application/json")
                .accept("application/json")
                .body(requestBody)
                .when()
                .put("/booking/" + bookingId)
                .then()
                .statusCode(403);
    }

    @Test(description = "TC-PATCH-03: Partial update without token should return 403")
    public void partialUpdateBookingWithoutToken_shouldReturn403() {

        int bookingId = createBooking();

        String requestBody = """
                {
                    "firstname":"NoAuthPatch"
                }
                """;

        given()
                .contentType("application/json")
                .accept("application/json")
                .body(requestBody)
                .when()
                .patch("/booking/" + bookingId)
                .then()
                .statusCode(403);
    }

    @Test(description = "TC-DEL-02: Delete booking without token should return 403")
    public void deleteBookingWithoutToken_shouldReturn403() {

        int bookingId = createBooking();

        given()
                .when()
                .delete("/booking/" + bookingId)
                .then()
                .statusCode(403);
    }
}