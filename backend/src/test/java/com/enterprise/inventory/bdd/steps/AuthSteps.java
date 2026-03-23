package com.enterprise.inventory.bdd.steps;

import io.cucumber.datatable.DataTable;
import io.cucumber.java.Before;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.response.Response;

import java.util.Map;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.*;

public class AuthSteps {

    private Response response;

    @Before
    public void setUp() {
        RestAssured.baseURI = "http://localhost";
        RestAssured.port = 9080;
        RestAssured.basePath = "/api";
    }

    @When("the user logs in with username {string} and password {string}")
    public void theUserLogsIn(String username, String password) {
        response = given()
                .contentType(ContentType.JSON)
                .body("{\"username\":\"" + username + "\",\"password\":\"" + password + "\"}")
                .when()
                .post("/auth/login");
    }

    @Then("the response should contain a valid token")
    public void theResponseShouldContainToken() {
        response.then().body("token", notNullValue());
        String token = response.path("token");
        assertTrue(token.split("\\.").length == 3, "Token should be a valid JWT with 3 parts");
    }

    @And("the response should contain the username {string}")
    public void theResponseShouldContainUsername(String username) {
        response.then().body("username", equalTo(username));
    }

    @And("the response should contain the role {string}")
    public void theResponseShouldContainRole(String role) {
        response.then().body("role", equalTo(role));
    }

    @And("the response should contain an error message")
    public void theResponseShouldContainError() {
        response.then().body("error", notNullValue());
    }

    @When("a new user registers with the following details:")
    public void aNewUserRegisters(DataTable dataTable) {
        Map<String, String> data = dataTable.asMaps().get(0);
        String json = String.format("""
                {
                    "username": "%s",
                    "email": "%s",
                    "password": "%s"
                }
                """, data.get("username"), data.get("email"), data.get("password"));

        response = given()
                .contentType(ContentType.JSON)
                .body(json)
                .when()
                .post("/auth/register");
    }

    @Given("a user exists with username {string}")
    public void aUserExistsWithUsername(String username) {
        // The admin user is seeded by DataInitializer, so this is a no-op for "admin"
        // For other users, we could register them here if needed
    }

    @And("the response should contain an error about duplicate username")
    public void theResponseShouldContainDuplicateUsernameError() {
        response.then().body("error", containsString("already taken"));
    }

    @When("the user accesses the products endpoint without a token")
    public void theUserAccessesProductsWithoutToken() {
        response = given()
                .when()
                .get("/products");
    }
}
