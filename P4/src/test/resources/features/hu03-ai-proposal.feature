
Feature: Request AI-generated training proposals for scheduled sessions

  Scenario: BDD-06 - Accept and retrieve a valid AI-generated proposal
    Given dojo "DOJO-01" has the scheduled session "SES-001"
    And the AI provider returns the following JSON:
      """json
      {
        "proposalId": "PROP-IA-001",
        "durationMinutes": 45,
        "exercises": [
          {
            "type": "TECHNICAL",
            "description": "Basic BO movements",
            "durationMinutes": 25,
            "requiredWeapons": ["BO"]
          },
          {
            "type": "PHYSICAL",
            "description": "Low-intensity mobility",
            "durationMinutes": 20,
            "intensity": "LOW"
          }
        ]
      }
      """
    When the sensei requests an AI proposal for session "SES-001"
    Then the proposal is accepted
    And proposal "PROP-IA-001" can be retrieved with 45 minutes, 2 exercises, for dojo "DOJO-01" and session "SES-001"

    
  Scenario: BDD-07 - Reject proposal exceeding session duration before checking intensity
    Given dojo "DOJO-01" has the scheduled session "SES-001"
    And the AI provider returns the following JSON:
      """json
      {
        "proposalId": "PROP-IA-002",
        "durationMinutes": 75,
        "exercises": [
          {
            "type": "PHYSICAL",
            "description": "High-intensity physical training",
            "durationMinutes": 75,
            "intensity": "HIGH"
          }
        ]
      }
      """
    When the sensei requests an AI proposal for session "SES-001"
    Then the proposal is rejected with reason "PROPOSAL_EXCEEDS_AVAILABLE_DURATION"
    And proposal "PROP-IA-002" is not registered
    