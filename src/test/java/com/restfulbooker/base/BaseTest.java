package com.restfulbooker.base;

import io.restassured.RestAssured;
import org.testng.annotations.BeforeClass;

public class BaseTest {

    @BeforeClass
    public void setupBase() {

        RestAssured.baseURI =
                "https://restful-booker.herokuapp.com";
    }
}