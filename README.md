# Restful Booker API Automation Testing

API Automation Testing Project for Restful Booker using Java, RestAssured, TestNG, and Maven.

---

## Project Overview

This project validates the core functionality of the Restful Booker API, including authentication, booking CRUD operations, negative scenarios, filtering functionality, and a complete end-to-end booking lifecycle.

The project was developed as part of API Testing and Automation Testing practice using industry-standard tools and best practices.

---

## Tech Stack

* Java
* RestAssured
* TestNG
* Maven
* IntelliJ IDEA

---

## Application Under Test

Base URL:

https://restful-booker.herokuapp.com

---

## Project Structure

```text
src
└── test
    └── java
        └── com.restfulbooker
            ├── base
            │   └── BaseTest.java
            │
            └── tests
                ├── AuthTests.java
                ├── BookingTests.java
                └── BookingE2ETest.java

testng.xml
pom.xml
README.md
```

---

## Test Coverage

### Authentication Module

| TC ID      | Scenario                                   |
| ---------- | ------------------------------------------ |
| TC-AUTH-01 | Generate auth token with valid credentials |
| TC-AUTH-02 | Login with wrong password                  |
| TC-AUTH-03 | Login with empty username                  |
| TC-AUTH-04 | Login with missing username field          |
| TC-AUTH-05 | Login with empty request body              |

---

### Booking Module

#### Positive Test Cases

| TC ID       | Scenario                                      |
| ----------- | --------------------------------------------- |
| TC-BOOK-01  | Create booking with valid data                |
| TC-GET-01   | Get all bookings                              |
| TC-GET-02   | Get booking by valid ID                       |
| TC-GET-06   | Verify booking response schema                |
| TC-FIL-01   | Filter bookings by firstname                  |
| TC-FIL-02   | Filter bookings by lastname                   |
| TC-FIL-03   | Filter bookings by checkin and checkout dates |
| TC-PUT-01   | Update booking with valid token               |
| TC-PATCH-01 | Partial update booking with valid token       |
| TC-DEL-01   | Delete booking with valid token               |

---

#### Negative Test Cases

| TC ID       | Scenario                                        |
| ----------- | ----------------------------------------------- |
| TC-GET-03   | Get non-existing booking                        |
| TC-GET-04   | Get booking with invalid ID                     |
| TC-BOOK-02  | Create booking with missing firstname           |
| TC-BOOK-05  | Create booking with invalid totalprice datatype |
| TC-BOOK-07  | Create booking with checkin after checkout      |
| TC-BOOK-10  | Create booking with negative totalprice         |
| TC-PUT-02   | Update booking without token                    |
| TC-PATCH-03 | Partial update booking without token            |
| TC-DEL-02   | Delete booking without token                    |

---

## End-to-End Scenario

### Booking Lifecycle Flow

1. Generate Authentication Token
2. Create Booking
3. Retrieve Created Booking
4. Update Booking
5. Verify Updated Booking
6. Partially Update Booking
7. Verify Partial Update
8. Delete Booking
9. Verify Booking Deletion

---

## Automation Features

* Positive Testing
* Negative Testing
* CRUD Operations Testing
* Authentication Testing
* Authorization Testing
* Data Validation
* Response Validation
* Schema Verification
* End-to-End Testing

---

## Test Execution

Run all tests using TestNG Suite:

```bash
mvn test -DsuiteXmlFile=testng.xml
```

Or directly from IntelliJ IDEA:

```text
Right Click → testng.xml → Run
```

---

## Expected Results

* Authentication endpoints validated successfully.
* Booking CRUD operations validated successfully.
* Authorization rules validated successfully.
* Negative scenarios validated successfully.
* End-to-End booking lifecycle validated successfully.

---

## Notes

Restful Booker is a public practice API designed for API testing and automation learning.

Some responses intentionally differ from standard REST conventions. For example:

* DELETE operation returns HTTP 201 instead of HTTP 204.
* Invalid authentication requests return HTTP 200 with a failure message instead of HTTP 401.

These behaviors were validated according to the actual API implementation.

---

## Author

Salma Mizar

Software QA Engineer 

Built using:
Java • RestAssured • TestNG • Maven
