# Diagrama UML — Corte tras HU-01 (`43f5eae`)

```mermaid
classDiagram
    direction TB

    namespace application_usecase {
        class RegisterProposalUseCase {
            -DojoRepository dojoRepository
            -TrainingProposalRepository proposalRepository
            +register(dojoId, sessionId, proposalId, durationMinutes) RegistrationResult
        }
        class RegistrationResult {
            <<record>>
            +accepted() boolean
            +rejectionReason() Optional~RejectionReason~
            +accept()\$ RegistrationResult
            +reject(reason)\$ RegistrationResult
        }
    }

    namespace domain_port {
        class DojoRepository {
            <<interface>>
            +findById(dojoId) Optional~Dojo~
        }
        class TrainingProposalRepository {
            <<interface>>
            +save(proposal) void
            +findById(proposalId) Optional~TrainingProposal~
        }
    }

    namespace domain_model {
        class Dojo {
            +findSessionById(sessionId) Optional~TrainingSession~
        }
        class TrainingSession {
            +maximumDurationMinutes() int
        }
        class TrainingProposal {
            <<record>>
            +id() String
            +dojoId() String
            +sessionId() String
            +durationMinutes() int
        }
        class RejectionReason {
            <<enumeration>>
            INVALID_PROPOSAL_DURATION
            PROPOSAL_EXCEEDS_AVAILABLE_DURATION
        }
    }

    namespace infrastructure_persistence {
        class InMemoryDojoRepository
        class InMemoryTrainingProposalRepository {
            -Map~String, TrainingProposal~ proposals
            +save(proposal) void
            +findById(proposalId) Optional~TrainingProposal~
        }
    }

    RegisterProposalUseCase --> DojoRepository : consulta catálogo
    RegisterProposalUseCase --> TrainingProposalRepository : persiste propuesta
    RegisterProposalUseCase ..> RegistrationResult : devuelve
    RegisterProposalUseCase ..> TrainingProposal : crea
    RegisterProposalUseCase ..> Dojo : consulta sesión
    RegisterProposalUseCase ..> TrainingSession : valida duración máx.
    RegistrationResult --> RejectionReason : motivo opcional
    Dojo "1" *-- "*" TrainingSession : programa
    DojoRepository ..> Dojo
    TrainingProposalRepository ..> TrainingProposal
    InMemoryDojoRepository ..|> DojoRepository
    InMemoryTrainingProposalRepository ..|> TrainingProposalRepository
``` 
