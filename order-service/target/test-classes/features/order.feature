Feature: Order and Payment Processing Flow
  As a user of the Order & Payment System
  I want to be able to place orders and have them processed
  So that I can receive my products after successful payment

  Background:
    Given the Order service is running on port 8082

  Scenario: Successfully placing an order
    Given a user with ID 1 exists
    When the user places an order for "Laptop" with amount 1299.99
    Then the order should be created with status "PENDING"
    And the order ID should be returned

  Scenario: Order triggers Kafka payment event
    Given a valid order request exists
    When the order is submitted via POST /api/orders
    Then the response status should be 201
    And the response body should contain field "status" with value "PENDING"
    And the Kafka topic "order-created" should receive an event

  Scenario: Get order by ID
    Given an existing order with ID 1
    When a GET request is made to /api/orders/1
    Then the response status should be 200
    And the order details should be returned

  Scenario: Get non-existent order returns 404
    When a GET request is made to /api/orders/9999
    Then the response status should be 404
    And the error message should contain "not found"

  Scenario: Create order with invalid data returns 400
    When the user places an order with missing product name
    Then the response status should be 400
    And validation errors should be returned

  Scenario: Retrieve orders for a specific user
    Given user with ID 1 has placed 2 orders
    When a GET request is made to /api/orders/user/1
    Then the response status should be 200
    And the list should contain 2 or more orders
