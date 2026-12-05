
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
    
    
  Scenario: BDD-08 - Reject malformed JSON returned by AI provider
    Given dojo "DOJO-01" has the scheduled session "SES-001"
    And the AI provider returns the following JSON:
      """json
      {
        "proposalId": "PROP-IA-010",
        "durationMinutes": 30,
        {
          "type": "COMBINED",
          "description": "Basic mixed training",
          "durationMinutes": 30,
          "technical": {
            "description": "BO basics",
            "durationMinutes": 15,
            "requiredWeapons": ["BO"]
          },
          "physical": {
            "description": "Mobility",
            "durationMinutes": 15,
            "intensity": "LOW"
          }
        }
      }
      """
    When the sensei requests an AI proposal for session "SES-001"
    Then the proposal is rejected with reason "EXTERNAL_RESPONSE_INVALID"
    And proposal "PROP-IA-010" is not registered
    
    
  Scenario: BDD-09 - Reject AI provider access error
    Given dojo "DOJO-01" has the scheduled session "SES-001"
    And the AI provider returns the following JSON:
      """json
      {"error": "Invalid access"}
      """
    When the sensei requests an AI proposal for session "SES-001"
    Then the proposal is rejected with reason "AI_SERVICE_UNAVAILABLE"
    And no proposal is registered for session "SES-001"
    
    
  Scenario: BDD-10 - Accept valid combined exercise
    Given dojo "DOJO-01" has the scheduled session "SES-001"
    And the AI provider returns the following JSON:
      """json
      {
        "proposalId": "PROP-IA-010",
        "durationMinutes": 30,
        "exercises": [{
          "type": "COMBINED",
          "description": "Basic mixed training",
          "durationMinutes": 30,
          "technical": {
            "description": "BO basics",
            "durationMinutes": 15,
            "requiredWeapons": ["BO"]
          },
          "physical": {
            "description": "Mobility",
            "durationMinutes": 15,
            "intensity": "LOW"
          }
        }]
      }
      """
    When the sensei requests an AI proposal for session "SES-001"
    Then the proposal is accepted
    And proposal "PROP-IA-010" can be retrieved with 30 minutes, 1 exercises, for dojo "DOJO-01" and session "SES-001"
    
    
  Scenario: BDD-11 - Reject combined exercise requiring unavailable weapon
    Given dojo "DOJO-01" has the scheduled session "SES-001"
    And the AI provider returns the following JSON:
      """json
      {
        "proposalId": "PROP-IA-010",
        "durationMinutes": 30,
        "exercises": [{
          "type": "COMBINED",
          "description": "Basic mixed training",
          "durationMinutes": 30,
          "technical": {
            "description": "BO basics",
            "durationMinutes": 15,
            "requiredWeapons": ["NUNCHAKU"]
          },
          "physical": {
            "description": "Mobility",
            "durationMinutes": 15,
            "intensity": "LOW"
          }
        }]
      }
      """
    When the sensei requests an AI proposal for session "SES-001"
    Then the proposal is rejected with reason "REQUIRED_WEAPON_UNAVAILABLE"
    And proposal "PROP-IA-010" is not registered
    
    
  Scenario: BDD-12 - Reject combined exercise with disallowed physical intensity
    Given dojo "DOJO-01" has the scheduled session "SES-001"
    And the AI provider returns the following JSON:
      """json
      {
        "proposalId": "PROP-IA-010",
        "durationMinutes": 30,
        "exercises": [{
          "type": "COMBINED",
          "description": "Basic mixed training",
          "durationMinutes": 30,
          "technical": {
            "description": "BO basics",
            "durationMinutes": 15,
            "requiredWeapons": ["BO"]
          },
          "physical": {
            "description": "Mobility",
            "durationMinutes": 15,
            "intensity": "HIGH"
          }
        }]
      }
      """
    When the sensei requests an AI proposal for session "SES-001"
    Then the proposal is rejected with reason "INTENSITY_NOT_ALLOWED"
    And proposal "PROP-IA-010" is not registered
    
    
    
  Scenario: BDD-13d - Reject unbalanced combined exercise
    Given dojo "DOJO-01" has the scheduled session "SES-001"
    And the AI provider returns the following JSON:
      """json
      {
        "proposalId": "PROP-IA-010",
        "durationMinutes": 30,
        "exercises": [{
          "type": "COMBINED",
          "description": "Basic mixed training",
          "durationMinutes": 30,
          "technical": {
            "description": "BO basics",
            "durationMinutes": 11,
            "requiredWeapons": ["BO"]
          },
          "physical": {
            "description": "Mobility",
            "durationMinutes": 19,
            "intensity": "LOW"
          }
        }]
      }
      """
    When the sensei requests an AI proposal for session "SES-001"
    Then the proposal is rejected with reason "COMBINED_EXERCISE_UNBALANCED"
    And proposal "PROP-IA-010" is not registered
    