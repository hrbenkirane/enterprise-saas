package com.enterprise.inventory.integration;

import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.*;

import static io.restassured.RestAssured.*;
import static org.hamcrest.Matchers.*;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class ReportResourceIT {

    private static String authToken;

    @BeforeAll
    static void setUp() {
        RestAssured.baseURI = "http://localhost";
        RestAssured.port = 9080;
        RestAssured.basePath = "/api";

        authToken = given()
                .contentType(ContentType.JSON)
                .body("{\"username\":\"admin\",\"password\":\"admin123\"}")
                .when()
                .post("/auth/login")
                .then()
                .statusCode(200)
                .extract()
                .path("token");
    }

    @Test
    @Order(1)
    void getInventorySummary_shouldReturnSummary() {
        given()
                .header("Authorization", "Bearer " + authToken)
                .when()
                .get("/reports/summary")
                .then()
                .statusCode(200)
                .body("totalProducts", greaterThanOrEqualTo(0))
                .body("totalCategories", greaterThanOrEqualTo(0))
                .body("totalSuppliers", greaterThanOrEqualTo(0))
                .body("totalInventoryValue", notNullValue());
    }

    @Test
    @Order(2)
    void getLowStockReport_shouldReturnItems() {
        given()
                .header("Authorization", "Bearer " + authToken)
                .queryParam("threshold", 10)
                .when()
                .get("/reports/low-stock")
                .then()
                .statusCode(200)
                .body("size()", greaterThanOrEqualTo(0));
    }

    @Test
    @Order(3)
    void getCategoryDistribution_shouldReturnDistribution() {
        given()
                .header("Authorization", "Bearer " + authToken)
                .when()
                .get("/reports/category-distribution")
                .then()
                .statusCode(200)
                .body("size()", greaterThanOrEqualTo(0));
    }

    @Test
    @Order(4)
    void getSupplierReport_shouldReturnReport() {
        given()
                .header("Authorization", "Bearer " + authToken)
                .when()
                .get("/reports/suppliers")
                .then()
                .statusCode(200)
                .body("size()", greaterThanOrEqualTo(0));
    }
}
