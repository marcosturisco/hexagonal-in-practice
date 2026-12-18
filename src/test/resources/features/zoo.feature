Feature: Zoo administration
  As a zoo keeper
  I want to register and list animals
  So that I always know who lives in the zoo

  Scenario: Register new animals
    Given the zoo has no animals
    When the keeper registers the following animals
      | name  | species         | age |
      | Lion  | Panthera leo    | 10  |
      | Tiger | Panthera tigris | 19  |
    Then the zoo should have 2 animals
    And every new animal should be inactive

  Scenario: List all registered animals
    Given the zoo has the following animals
      | name  | species         | age |
      | Lion  | Panthera leo    | 10  |
      | Tiger | Panthera tigris | 19  |
    When the keeper lists all animals
    Then the list should contain "Lion" and "Tiger"

  Scenario: Refuse an animal with a negative age
    When the keeper registers an animal named "Lion" of species "Panthera leo" aged -1
    Then the registration should be rejected with "Age cannot be negative"
    And the zoo should have 0 animals
