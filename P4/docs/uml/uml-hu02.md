# Diagrama de clases — HU-02 (Propuesta detallada con ejercicios)

Evolución del modelo tras completar HU-02: se introduce la jerarquía polimórfica `Exercise` (`TechnicalExercise` y `PhysicalExercise`), la matriz de intensidades en `TrainingLevel` y los nuevos motivos de rechazo en `RejectionReason`, dejando `RegisterProposalUseCase` desacoplado de los tipos concretos de ejercicio.

```mermaid
classDiagram
    class RegisterProposalUseCase {
        -DojoRepository dojoRepository
        -TrainingProposalRepository proposalRepository
        +register(dojoId, sessionId, proposalId, durationMinutes) RegistrationResult
        +register(dojoId, sessionId, proposalId, durationMinutes, exercises) RegistrationResult
    }

    class RegistrationResult {
        <<record>>
        +boolean accepted
        +Optional~RejectionReason~ rejectionReason
        +accept() RegistrationResult
        +reject(RejectionReason) RegistrationResult
    }

    class RejectionReason {
        <<enumeration>>
        INVALID_PROPOSAL_DURATION
        PROPOSAL_EXCEEDS_AVAILABLE_DURATION
        EXERCISES_REQUIRED
        INVALID_EXERCISE_DURATION
        EXERCISE_DURATION_MISMATCH
        REQUIRED_WEAPON_UNAVAILABLE
        INTENSITY_NOT_ALLOWED
    }

    class DojoRepository {
        <<interface>>
        +findById(String) Optional~Dojo~
    }

    class TrainingProposalRepository {
        <<interface>>
        +save(TrainingProposal) void
        +findById(String) Optional~TrainingProposal~
    }

    class Dojo {
        +id() String
        +weapons() Set~Weapon~
        +findSessionById(String) Optional~TrainingSession~
    }

    class TrainingSession {
        +id() String
        +maximumDurationMinutes() int
        +level() TrainingLevel
    }

    class TrainingLevel {
        <<enumeration>>
        BEGINNER
        INTERMEDIATE
        ADVANCED
        +allows(ExerciseIntensity) boolean
    }

    class TrainingProposal {
        <<record>>
        +String id
        +String dojoId
        +String sessionId
        +int durationMinutes
        +List~Exercise~ exercises
    }

    class Exercise {
        <<interface>>
        +durationMinutes() int
        +isIntensityAllowedFor(TrainingLevel) boolean
        +areWeaponsAvailableIn(Dojo) boolean
    }

    class TechnicalExercise {
        <<record>>
        +int durationMinutes
        +Set~Weapon~ requiredWeapons
        +areWeaponsAvailableIn(Dojo) boolean
    }

    class PhysicalExercise {
        <<record>>
        +int durationMinutes
        +ExerciseIntensity intensity
        +isIntensityAllowedFor(TrainingLevel) boolean
    }

    class ExerciseIntensity {
        <<enumeration>>
        LOW
        MEDIUM
        HIGH
    }

    class Weapon {
        <<record>>
        +String name
    }

    RegisterProposalUseCase --> DojoRepository
    RegisterProposalUseCase --> TrainingProposalRepository
    RegisterProposalUseCase --> RegistrationResult
    RegisterProposalUseCase ..> Exercise : validates polymorphically
    RegistrationResult --> RejectionReason
    Dojo "1" *-- "*" TrainingSession
    Dojo "1" o-- "*" Weapon : available
    TrainingSession --> TrainingLevel
    TrainingLevel ..> ExerciseIntensity : allows
    TrainingProposal "1" *-- "*" Exercise
    Exercise <|.. TechnicalExercise
    Exercise <|.. PhysicalExercise
    TechnicalExercise --> "*" Weapon : requires
    PhysicalExercise --> ExerciseIntensity
```