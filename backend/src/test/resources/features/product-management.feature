Feature: Product Management
  As an inventory manager
  I want to manage products in the system
  So that I can track inventory accurately

  Background:
    Given the user is authenticated as "admin" with password "admin123"

  Scenario: Create a new product
    When the user creates a product with the following details:
      | name        | description    | sku       | price | quantity |
      | Test Widget | A test product | BDD-001   | 19.99 | 50       |
    Then the response status should be 201
    And the response should contain the product name "Test Widget"
    And the response should contain the SKU "BDD-001"

  Scenario: Update an existing product
    Given a product exists with SKU "BDD-UPD-001"
    When the user updates the product name to "Updated Widget"
    Then the response status should be 200
    And the response should contain the product name "Updated Widget"

  Scenario: Delete a product
    Given a product exists with SKU "BDD-DEL-001"
    When the user deletes the product
    Then the response status should be 204
    And the product should no longer exist

  Scenario: Search products by name
    Given the following products exist:
      | name            | sku       | price | quantity |
      | Wireless Mouse  | BDD-S-001 | 29.99 | 100      |
      | Wired Mouse     | BDD-S-002 | 14.99 | 200      |
      | Keyboard        | BDD-S-003 | 49.99 | 75       |
    When the user searches for products with name "Mouse"
    Then the response status should be 200
    And the response should contain 2 products

  Scenario: Batch import products
    When the user imports the following products:
      | name           | sku        | price | quantity |
      | Batch Item 1   | BDD-B-001  | 9.99  | 10       |
      | Batch Item 2   | BDD-B-002  | 19.99 | 20       |
      | Batch Item 3   | BDD-B-003  | 29.99 | 30       |
    Then the response status should be 200
    And the import result should show 3 total rows
    And the import result should show 3 successful imports
