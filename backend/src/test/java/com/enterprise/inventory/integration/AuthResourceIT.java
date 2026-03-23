package com.enterprise.inventory.integration;

import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.*;

import static io.restassured.RestAssured.*;
import static org.hamcrest.Matchers.*;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class AuthResourceIT {

    @BeforeAll
    static void setUp() {
        RestAssured.baseURI = "http://localhost";
        RestAssured.port = 9080;
        RestAssured.basePath = "/api";
    }

    @Test
    @Order(1)
    void login_shouldReturnToken_withValidCredentials() {
        given()
                .contentType(ContentType.JSON)
                .body("{\"username\":\"admin\",\"password\":\"admin123\"}")
                .when()
                .post("/auth/login")
                .then()
                .statusCode(200)
                .body("token", notNullValue())
                .body("username", equalTo("admin"))
                .body("role", equalTo("ADMIN"))
                .body("expiresAt", greaterThan(0L));
    }

    @Test
    @Order(2)
    void login_shouldReturn401_withInvalidCredentials() {
        given()
                .contentType(ContentType.JSON)
                .body("{\"username\":\"admin\",\"password\":\"wrongpassword\"}")
                .when()
                .post("/auth/login")
                .then()
                .statusCode(401)
                .body("error", notNullValue());
    }

    @Test
    @Order(3)
    void login_shouldReturn400_withMissingUsername() {
        given()
                .contentType(ContentType.JSON)
                .body("{\"username\":\"\",\"password\":\"admin123\"}")
                .when()
                .post("/auth/login")
                .then()
                .statusCode(400);
    }

    @Test
    @Order(4)
    void register_shouldReturn201_withValidData() {
        String json = """
                {
                    "username": "ituser",
                    "email": "ituser@test.com",
                    "password": "password123"
                }
                """;

        given()
                .contentType(ContentType.JSON)
                .body(json)
                .when()
                .post("/auth/register")
                .then()
                .statusCode(201)
                .body("token", notNullValue())
                .body("username", equalTo("ituser"))
                .body("role", equalTo("USER"));
    }

    @Test
    @Order(5)
    void register_shouldReturn400_whenUsernameExists() {
        String json = """
                {
                    "username": "admin",
                    "email": "newemail@test.com",
                    "password": "password123"
                }
                """;

        given()
                .contentType(ContentType.JSON)
                .body(json)
                .when()
                .post("/auth/register")
                .then()
                .statusCode(400)
                .body("error", containsString("already taken"));
    }

    @Test
    @Order(6)
    void validateToken_shouldReturn200_forValidToken() {
        String token = given()
                .contentType(ContentType.JSON)
                .body("{\"username\":\"admin\",\"password\":\"admin123\"}")
                .when()
                .post("/auth/login")
                .then()
                .extract()
                .path("token");

        given()
                .queryParam("token", token)
                .when()
                .get("/auth/validate")
                .then()
                .statusCode(200)
                .body("valid", equalTo(true));
    }

    @Test
    @Order(7)
    void validateToken_shouldReturn401_forInvalidToken() {
        given()
                .queryParam("token", "invalid-token")
                .when()
                .get("/auth/validate")
                .then()
                .statusCode(401)
                .body("valid", equalTo(false));
    }
}
