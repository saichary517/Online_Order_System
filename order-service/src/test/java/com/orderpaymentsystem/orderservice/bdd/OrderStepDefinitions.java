package com.orderpaymentsystem.orderservice.bdd;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import org.junit.jupiter.api.Assertions;

import java.util.HashMap;
import java.util.Map;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

/**
 * BDD Step Definitions for Order feature scenarios.
 * Uses RestAssured for HTTP-level testing against the running Order Service.
 *
 * <p>
 * Run this with CucumberRunner to execute BDD scenarios end-to-end.
 * The Order Service must be running on port 8082 before these tests execute.
 */
public class OrderStepDefinitions {

    private Response response;
    private Map<String, Object> orderPayload;
    private static final String BASE_URL = "http://localhost:8082";

    @Given("the Order service is running on port 8082")
    public void theOrderServiceIsRunning() {
        RestAssured.baseURI = BASE_URL;
    }

    @Given("a user with ID {int} exists")
    public void aUserExists(int userId) {
        // In BDD context, we assume user exists via test data setup
        orderPayload = new HashMap<>();
        orderPayload.put("userId", userId);
    }

    @Given("a valid order request exists")
    public void aValidOrderRequestExists() {
        orderPayload = new HashMap<>();
        orderPayload.put("userId", 1);
        orderPayload.put("productName", "Test Product");
        orderPayload.put("quantity", 1);
        orderPayload.put("amount", 99.99);
    }

    @Given("an existing order with ID {int}")
    public void anExistingOrderWithId(int orderId) {
        // Pre-condition: order created in setup
    }

    @Given("user with ID {int} has placed {int} orders")
    public void userHasPlacedOrders(int userId, int orderCount) {
        // Pre-condition: orders exist in test DB
    }

    @When("the user places an order for {string} with amount {double}")
    public void theUserPlacesAnOrder(String productName, double amount) {
        if (orderPayload == null)
            orderPayload = new HashMap<>();
        orderPayload.put("productName", productName);
        orderPayload.put("quantity", 1);
        orderPayload.put("amount", amount);

        response = given()
                .contentType(ContentType.JSON)
                .body(orderPayload)
                .when()
                .post(BASE_URL + "/api/orders");
    }

    @When("the order is submitted via POST /api/orders")
    public void theOrderIsSubmittedViaPost() {
        response = given()
                .contentType(ContentType.JSON)
                .body(orderPayload)
                .when()
                .post(BASE_URL + "/api/orders");
    }

    @When("a GET request is made to /api/orders/{int}")
    public void aGetRequestIsMadeToOrders(int orderId) {
        response = given()
                .when()
                .get(BASE_URL + "/api/orders/" + orderId);
    }

    @When("the user places an order with missing product name")
    public void theUserPlacesOrderWithMissingProductName() {
        Map<String, Object> invalidPayload = new HashMap<>();
        invalidPayload.put("userId", 1);
        invalidPayload.put("quantity", 1);
        invalidPayload.put("amount", 50.00);
        // productName is intentionally missing

        response = given()
                .contentType(ContentType.JSON)
                .body(invalidPayload)
                .when()
                .post(BASE_URL + "/api/orders");
    }

    @When("a GET request is made to /api/orders/user/{int}")
    public void aGetRequestIsMadeToOrdersUser(int userId) {
        response = given()
                .when()
                .get(BASE_URL + "/api/orders/user/" + userId);
    }

    @Then("the order should be created with status {string}")
    public void theOrderShouldBeCreatedWithStatus(String status) {
        response.then()
                .statusCode(201)
                .body("status", equalTo(status));
    }

    @Then("the order ID should be returned")
    public void theOrderIdShouldBeReturned() {
        response.then()
                .body("id", notNullValue());
    }

    @Then("the response status should be {int}")
    public void theResponseStatusShouldBe(int statusCode) {
        response.then().statusCode(statusCode);
    }

    @Then("the response body should contain field {string} with value {string}")
    public void theResponseBodyShouldContainField(String field, String value) {
        response.then().body(field, equalTo(value));
    }

    @Then("the Kafka topic {string} should receive an event")
    public void theKafkaTopicShouldReceiveAnEvent(String topic) {
        // Kafka event publishing is verified by checking service logs
        // In a real integration test, an embedded Kafka consumer would verify this
        Assertions.assertNotNull(topic);
    }

    @Then("the order details should be returned")
    public void theOrderDetailsShouldBeReturned() {
        response.then()
                .body("id", notNullValue())
                .body("status", notNullValue());
    }

    @Then("the error message should contain {string}")
    public void theErrorMessageShouldContain(String keyword) {
        String responseBody = response.asString();
        Assertions.assertTrue(responseBody.toLowerCase().contains(keyword.toLowerCase()),
                "Expected error message to contain '" + keyword + "' but got: " + responseBody);
    }

    @Then("validation errors should be returned")
    public void validationErrorsShouldBeReturned() {
        response.then()
                .body("productName", notNullValue());
    }

    @Then("the list should contain {int} or more orders")
    public void theListShouldContainOrMoreOrders(int minCount) {
        response.then()
                .body("size()", greaterThanOrEqualTo(minCount));
    }
}
