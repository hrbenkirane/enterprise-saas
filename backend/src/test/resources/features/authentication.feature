Feature: Authentication
  As a user of the inventory system
  I want to authenticate and manage my account
  So that I can securely access the system

  Scenario: Successful login with valid credentials
    When the user logs in with username "admin" and password "admin123"
    Then the response status should be 200
    And the response should contain a valid token
    And the response should contain the username "admin"
    And the response should contain the role "ADMIN"

  Scenario: Failed login with invalid password
    When the user logs in with username "admin" and password "wrongpassword"
    Then the response status should be 401
    And the response should contain an error message

  Scenario: Failed login with non-existent user
    When the user logs in with username "nonexistent" and password "password123"
    Then the response status should be 401
    And the response should contain an error message

  Scenario: Successful user registration
    When a new user registers with the following details:
      | username | email            | password    |
      | bdduser  | bdd@test.com     | password123 |
    Then the response status should be 201
    And the response should contain a valid token
    And the response should contain the username "bdduser"

  Scenario: Registration fails with duplicate username
    Given a user exists with username "admin"
    When a new user registers with the following details:
      | username | email          | password    |
      | admin    | new@test.com   | password123 |
    Then the response status should be 400
    And the response should contain an error about duplicate username

  Scenario: Access denied without authentication
    When the user accesses the products endpoint without a token
    Then the response status should be 401
