package com.enterprise.inventory.integration;

import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.*;

import static io.restassured.RestAssured.*;
import static org.hamcrest.Matchers.*;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class ProductResourceIT {

    private static String authToken;

    @BeforeAll
    static void setUp() {
        RestAssured.baseURI = "http://localhost";
        RestAssured.port = 9080;
        RestAssured.basePath = "/api";

        // Login to get auth token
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
    void getAllProducts_shouldReturnPagedResults() {
        given()
                .header("Authorization", "Bearer " + authToken)
                .queryParam("page", 0)
                .queryParam("size", 10)
                .when()
                .get("/products")
                .then()
                .statusCode(200)
                .body("content", notNullValue())
                .body("page", equalTo(0))
                .body("size", equalTo(10))
                .body("totalElements", greaterThanOrEqualTo(0));
    }

    @Test
    @Order(2)
    void createProduct_shouldReturn201() {
        String productJson = """
                {
                    "name": "Test Product",
                    "description": "Integration test product",
                    "sku": "IT-TEST-001",
                    "price": 49.99,
                    "quantity": 25,
                    "categoryId": 1,
                    "supplierId": 1
                }
                """;

        given()
                .header("Authorization", "Bearer " + authToken)
                .contentType(ContentType.JSON)
                .body(productJson)
                .when()
                .post("/products")
                .then()
                .statusCode(201)
                .body("name", equalTo("Test Product"))
                .body("sku", equalTo("IT-TEST-001"))
                .body("price", equalTo(49.99f));
    }

    @Test
    @Order(3)
    void getProductById_shouldReturnProduct() {
        given()
                .header("Authorization", "Bearer " + authToken)
                .when()
                .get("/products/1")
                .then()
                .statusCode(200)
                .body("id", equalTo(1))
                .body("name", notNullValue());
    }

    @Test
    @Order(4)
    void getProductById_shouldReturn404_forInvalidId() {
        given()
                .header("Authorization", "Bearer " + authToken)
                .when()
                .get("/products/99999")
                .then()
                .statusCode(404);
    }

    @Test
    @Order(5)
    void searchProducts_shouldReturnResults() {
        given()
                .header("Authorization", "Bearer " + authToken)
                .queryParam("name", "Mouse")
                .when()
                .get("/products/search")
                .then()
                .statusCode(200)
                .body("size()", greaterThanOrEqualTo(0));
    }

    @Test
    @Order(6)
    void updateProduct_shouldReturn200() {
        String updateJson = """
                {
                    "name": "Updated Product",
                    "description": "Updated description",
                    "sku": "IT-TEST-001",
                    "price": 59.99,
                    "quantity": 30,
                    "categoryId": 1,
                    "supplierId": 1
                }
                """;

        given()
                .header("Authorization", "Bearer " + authToken)
                .contentType(ContentType.JSON)
                .body(updateJson)
                .when()
                .put("/products/1")
                .then()
                .statusCode(200)
                .body("name", equalTo("Updated Product"));
    }

    @Test
    @Order(7)
    void batchImport_shouldProcessProducts() {
        String batchJson = """
                [
                    {
                        "name": "Batch Product 1",
                        "description": "Batch import test",
                        "sku": "BATCH-001",
                        "price": 19.99,
                        "quantity": 50
                    },
                    {
                        "name": "Batch Product 2",
                        "description": "Batch import test",
                        "sku": "BATCH-002",
                        "price": 29.99,
                        "quantity": 30
                    }
                ]
                """;

        given()
                .header("Authorization", "Bearer " + authToken)
                .contentType(ContentType.JSON)
                .body(batchJson)
                .when()
                .post("/products/import")
                .then()
                .statusCode(200)
                .body("totalRows", equalTo(2))
                .body("successCount", greaterThanOrEqualTo(0));
    }

    @Test
    @Order(8)
    void exportProducts_shouldReturnAllProducts() {
        given()
                .header("Authorization", "Bearer " + authToken)
                .when()
                .get("/products/export")
                .then()
                .statusCode(200)
                .body("size()", greaterThan(0));
    }

    @Test
    @Order(9)
    void deleteProduct_shouldReturn204() {
        given()
                .header("Authorization", "Bearer " + authToken)
                .when()
                .delete("/products/1")
                .then()
                .statusCode(204);
    }
}
