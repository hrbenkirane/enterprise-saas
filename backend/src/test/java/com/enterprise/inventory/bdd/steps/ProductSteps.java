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

import java.util.List;
import java.util.Map;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.*;

public class ProductSteps {

    private Response response;
    private String authToken;
    private Long createdProductId;

    @Before
    public void setUp() {
        RestAssured.baseURI = "http://localhost";
        RestAssured.port = 9080;
        RestAssured.basePath = "/api";
    }

    @Given("the user is authenticated as {string} with password {string}")
    public void theUserIsAuthenticated(String username, String password) {
        authToken = given()
                .contentType(ContentType.JSON)
                .body("{\"username\":\"" + username + "\",\"password\":\"" + password + "\"}")
                .when()
                .post("/auth/login")
                .then()
                .statusCode(200)
                .extract()
                .path("token");
    }

    @When("the user creates a product with the following details:")
    public void theUserCreatesAProduct(DataTable dataTable) {
        Map<String, String> data = dataTable.asMaps().get(0);
        String json = String.format("""
                {
                    "name": "%s",
                    "description": "%s",
                    "sku": "%s",
                    "price": %s,
                    "quantity": %s
                }
                """, data.get("name"), data.get("description"), data.get("sku"),
                data.get("price"), data.get("quantity"));

        response = given()
                .header("Authorization", "Bearer " + authToken)
                .contentType(ContentType.JSON)
                .body(json)
                .when()
                .post("/products");

        if (response.statusCode() == 201) {
            createdProductId = response.path("id") instanceof Integer
                    ? ((Integer) response.path("id")).longValue()
                    : response.path("id");
        }
    }

    @Given("a product exists with SKU {string}")
    public void aProductExistsWithSku(String sku) {
        String json = String.format("""
                {
                    "name": "Temp Product %s",
                    "description": "Temporary product for testing",
                    "sku": "%s",
                    "price": 9.99,
                    "quantity": 10
                }
                """, sku, sku);

        Response createResponse = given()
                .header("Authorization", "Bearer " + authToken)
                .contentType(ContentType.JSON)
                .body(json)
                .when()
                .post("/products");

        createdProductId = createResponse.path("id") instanceof Integer
                ? ((Integer) createResponse.path("id")).longValue()
                : createResponse.path("id");
    }

    @When("the user updates the product name to {string}")
    public void theUserUpdatesTheProductName(String newName) {
        String json = String.format("""
                {
                    "name": "%s",
                    "description": "Updated description",
                    "sku": "BDD-UPD-001",
                    "price": 9.99,
                    "quantity": 10
                }
                """, newName);

        response = given()
                .header("Authorization", "Bearer " + authToken)
                .contentType(ContentType.JSON)
                .body(json)
                .when()
                .put("/products/" + createdProductId);
    }

    @When("the user deletes the product")
    public void theUserDeletesTheProduct() {
        response = given()
                .header("Authorization", "Bearer " + authToken)
                .when()
                .delete("/products/" + createdProductId);
    }

    @Given("the following products exist:")
    public void theFollowingProductsExist(DataTable dataTable) {
        List<Map<String, String>> products = dataTable.asMaps();
        for (Map<String, String> data : products) {
            String json = String.format("""
                    {
                        "name": "%s",
                        "description": "BDD test product",
                        "sku": "%s",
                        "price": %s,
                        "quantity": %s
                    }
                    """, data.get("name"), data.get("sku"), data.get("price"), data.get("quantity"));

            given()
                    .header("Authorization", "Bearer " + authToken)
                    .contentType(ContentType.JSON)
                    .body(json)
                    .when()
                    .post("/products");
        }
    }

    @When("the user searches for products with name {string}")
    public void theUserSearchesForProducts(String name) {
        response = given()
                .header("Authorization", "Bearer " + authToken)
                .queryParam("name", name)
                .when()
                .get("/products/search");
    }

    @When("the user imports the following products:")
    public void theUserImportsProducts(DataTable dataTable) {
        List<Map<String, String>> products = dataTable.asMaps();
        StringBuilder json = new StringBuilder("[");
        for (int i = 0; i < products.size(); i++) {
            Map<String, String> data = products.get(i);
            if (i > 0) json.append(",");
            json.append(String.format("""
                    {
                        "name": "%s",
                        "description": "Batch import",
                        "sku": "%s",
                        "price": %s,
                        "quantity": %s
                    }
                    """, data.get("name"), data.get("sku"), data.get("price"), data.get("quantity")));
        }
        json.append("]");

        response = given()
                .header("Authorization", "Bearer " + authToken)
                .contentType(ContentType.JSON)
                .body(json.toString())
                .when()
                .post("/products/import");
    }

    @Then("the response status should be {int}")
    public void theResponseStatusShouldBe(int statusCode) {
        assertEquals(statusCode, response.statusCode());
    }

    @And("the response should contain the product name {string}")
    public void theResponseShouldContainProductName(String name) {
        response.then().body("name", equalTo(name));
    }

    @And("the response should contain the SKU {string}")
    public void theResponseShouldContainSku(String sku) {
        response.then().body("sku", equalTo(sku));
    }

    @And("the product should no longer exist")
    public void theProductShouldNoLongerExist() {
        given()
                .header("Authorization", "Bearer " + authToken)
                .when()
                .get("/products/" + createdProductId)
                .then()
                .statusCode(404);
    }

    @And("the response should contain {int} products")
    public void theResponseShouldContainProducts(int count) {
        response.then().body("size()", equalTo(count));
    }

    @And("the import result should show {int} total rows")
    public void theImportResultShouldShowTotalRows(int totalRows) {
        response.then().body("totalRows", equalTo(totalRows));
    }

    @And("the import result should show {int} successful imports")
    public void theImportResultShouldShowSuccessfulImports(int successCount) {
        response.then().body("successCount", equalTo(successCount));
    }
}
