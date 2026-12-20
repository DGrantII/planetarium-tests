Feature: Moon requirements in the browser

  Scenario Outline:
    Given User logs in using credentials: "Batman", "Iamthenight1939"
    When User submits moon "<name>"
    Then "<name>" should be "<result>"
    Examples:
      | name                            | result  |
      | M                               | valid   |
      | Moon0000000000000000000000000   | valid   |
      |                                 | invalid |
      | Moon000000000000000000000000000 | invalid |
      | Moon-_ 2                        | valid   |
      | Moon-_ 2%                       | invalid |
      | Luna                            | invalid |
      | Titan                           | invalid |
      | Moon-_ 2                        | invalid |

  @PID2
  Scenario: Testing whitespace moon name
    Given User logs in using credentials: "Batman", "Iamthenight1939"
    When User submits moon "    "
    Then "    " should be "invalid"

  Scenario Outline: Validating moon names belong to their creator
    Given User logs in using credentials: "<username>", "<password>"
    Then The planets and moons should have 'owner' ID: "<id>"
    Examples:
      | username | password | id |
      | Batman   | Iamthenight1939 | 1 |
      | Superman | Iamop1938       | 2 |

  Scenario Outline: Moon image formats
    Given User logs in using credentials: "Batman", "Iamthenight1939"
    When User submits moon "<name>" with image "<path>"
    Then "<name>" should be "<result>"
    Examples:
      | name       | path | result  |
      | JPG Moon | /images/JPG-Moon.jpg | valid |
      | PNG Moon | /images/PNG-Moon.png | valid |
      | GIF Moon | /images/GIF-Moon.gif | invalid |

  Scenario Outline: Validating moon deletion
    Given User logs in using credentials: "Batman", "Iamthenight1939"
    When User submits moon "Test Moon"
    When User deletes moon "<name>"
    Then Deletion of "<name>" should be "<result>"
    Examples:
      | name | result |
      | Test Moon | valid |
      | Bad Moon  | invalid |

  Scenario: Validating moon deletion when planet is deleted
    Given User logs in using credentials: "Batman", "Iamthenight1939"
    When User submits planet "Sample Planet"
    When User submits moon "Sample Moon" under planet "Sample Planet"
    When User deletes planet "Sample Planet"
    Then Deletion of "Sample Moon" should be "valid"