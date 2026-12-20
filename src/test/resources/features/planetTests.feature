@home @planet
Feature: Planet requirements in the browser

  @PID1 @PID2 @PID3 @PID6 @AID2
  Scenario Outline: Planet name validation without an image
    Given User logs in using credentials: "Batman", "Iamthenight1939"
    When User submits planet "<name>"
    Then "<name>" should be "<result>"
    Examples:
      | name                            | result  |
      | p                               | valid   |
      | Planet00000000000000000000000   | valid   |
      |                                 | invalid |
      | Planet0000000000000000000000000 | invalid |
      | Planet_- 2                      | valid   |
      | Planet_- 2%                     | invalid |
      | Earth                           | invalid |
      | Mars                            | invalid |
      | Planet_- 2                      | invalid |

  @PID2
  Scenario: Testing whitespace planet name
    Given User logs in using credentials: "Batman", "Iamthenight1939"
    When User submits planet "    "
    Then "    " should be "invalid"

  # PID4: planets belong to their creator
  @PID4
  Scenario Outline: Validating planet names belong to their creator
    Given User logs in using credentials: "<username>", "<password>"
    Then The planets and moons should have 'owner' ID: "<id>"
    Examples:
      | username | password | id |
      | Batman   | Iamthenight1939 | 1 |
      | Superman | Iamop1938       | 2 |


  # PID5, PID7: image upload (workbook rows 25-27)
  @PID5 @PID7
  Scenario Outline: Planet image formats
    Given User logs in using credentials: "Batman", "Iamthenight1939"
    When User submits planet "<name>" with image "<path>"
    Then "<name>" should be "<result>"
    Examples:
      | name       | path | result  |
      | JPG Planet | /images/JPG-Planet.jpg | valid |
      | PNG Planet | /images/PNG-Planet.png | valid |
      | GIF Planet | /images/GIF-Planet.gif | invalid |

  Scenario Outline: Validating planet deletion
    Given User logs in using credentials: "Batman", "Iamthenight1939"
    When User submits planet "Test Planet"
    When User deletes planet "<name>"
    Then Deletion of "<name>" should be "<result>"
    Examples:
      | name | result |
      | Test Planet | valid |
      | Bad Planet  | invalid |
