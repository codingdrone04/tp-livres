Feature: books management

  Scenario: the user creates two books and retrieves the list sorted by title
    Given the user creates the book "Les Misérables" written by "Victor Hugo"
    And the user creates the book "Candide" written by "Voltaire"
    When the user gets all books
    Then the list should contain the following books in the same order
      | title          | author      |
      | Candide        | Voltaire    |
      | Les Misérables | Victor Hugo |

  Scenario: the user cannot create a book with a blank title
    When the user tries to create a book with a blank title
    Then the creation should be rejected
    And the list of books should be empty
