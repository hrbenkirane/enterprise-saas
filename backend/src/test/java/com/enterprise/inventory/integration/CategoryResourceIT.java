package com.enterprise.inventory.integration;

import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.*;

import static io.restassured.RestAssured.*;
import static org.hamcrest.Matchers.*;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class CategoryResourceIT {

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
    void getAllCategories_shouldReturnList() {
        given()
                .header("Authorization", "Bearer " + authToken)
                .when()
                .get("/categories")
                .then()
                .statusCode(200)
                .body("size()", greaterThanOrEqualTo(0));
    }

    @Test
    @Order(2)
    void createCategory_shouldReturn201() {
        String json = """
                {
                    "name": "IT Test Category",
                    "description": "Created by integration test"
                }
                """;

        given()
                .header("Authorization", "Bearer " + authToken)
                .contentType(ContentType.JSON)
                .body(json)
                .when()
                .post("/categories")
                .then()
                .statusCode(201)
                .body("name", equalTo("IT Test Category"));
    }

    @Test
    @Order(3)
    void getCategoryById_shouldReturn200() {
        given()
                .header("Authorization", "Bearer " + authToken)
                .when()
                .get("/categories/1")
                .then()
                .statusCode(200)
                .body("id", equalTo(1));
    }

    @Test
    @Order(4)
    void updateCategory_shouldReturn200() {
        String json = """
                {
                    "name": "Updated Category",
                    "description": "Updated by integration test"
                }
                """;

        given()
                .header("Authorization", "Bearer " + authToken)
                .contentType(ContentType.JSON)
                .body(json)
                .when()
                .put("/categories/1")
                .then()
                .statusCode(200)
                .body("name", equalTo("Updated Category"));
    }

    @Test
    @Order(5)
    void getCategoryById_shouldReturn404_forInvalidId() {
        given()
                .header("Authorization", "Bearer " + authToken)
                .when()
                .get("/categories/99999")
                .then()
                .statusCode(404);
    }
}
