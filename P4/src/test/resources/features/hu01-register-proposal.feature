Feature: Register a training proposal for a scheduled session

  Scenario Outline: <scenarioId> - Register a proposal that fits the selected session
    Given dojo "DOJO-01" has the scheduled session "SES-001"
    When the sensei registers proposal "<proposalId>" of <duration> minutes for session "SES-001"
    Then the proposal is accepted
    And proposal "<proposalId>" can be retrieved with <duration> minutes for dojo "DOJO-01" and session "SES-001"

    Examples:
      | scenarioId | proposalId | duration |
      | BDD-01a    | PROP-001   | 45       |
      | BDD-01b    | PROP-004   | 59       |
      | BDD-01c    | PROP-005   | 60       |
      | BDD-01d    | PROP-006   | 1        |