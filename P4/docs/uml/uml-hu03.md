# Diagrama de clases — HU-03 (Propuestas generadas por IA y ejercicios combinados)

**Corte del código representado:** [`2699471`](https://github.com/javiersanchezdolera777-blip/CalSo-JSD-DSC/commit/2699471) — `TDD-FEAT HU-03 BDD-07+BDD-13b+BDD-13c+BDD-13d+BDD-13e: respetar prioridad de validaciones`.

El diagrama recoge el estado final de HU-03: solicitud de una propuesta al proveedor IA a través de un puerto, interpretación y validación estructural de la respuesta, creación de ejercicios combinados y reutilización del caso de uso de registro existente.

```mermaid
classDiagram
    direction TB

    namespace application_usecase {
        class RequestAiProposalUseCase {
            -DojoRepository dojoRepository
            -AiProposalProvider aiProposalProvider
            -RegisterProposalUseCase registerProposalUseCase
            +request(dojoId, sessionId) RegistrationResult
            -validateProposalStructure(root, session) Optional~RejectionReason~
            -parseExercises(exercisesNode) List~Exercise~
        }
        class RegisterProposalUseCase {
            -DojoRepository dojoRepository
            -TrainingProposalRepository proposalRepository
            +register(dojoId, sessionId, proposalId, durationMinutes) RegistrationResult
            +register(dojoId, sessionId, proposalId, durationMinutes, exercises) RegistrationResult
        }
        class RegistrationResult {
            <<record>>
            +accepted() boolean
            +rejectionReason() Optional~RejectionReason~
            +accept()$ RegistrationResult
            +reject(reason)$ RegistrationResult
        }
    }

    namespace domain_port {
        class AiProposalProvider {
            <<interface>>
            +requestProposal(dojo, session) String
        }
        class DojoRepository {
            <<interface>>
            +findAllInSelectionOrder() List~Dojo~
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
            <<record>>
            +id() String
            +weapons() Set~Weapon~
            +sessions() Set~TrainingSession~
            +findSessionById(sessionId) Optional~TrainingSession~
        }
        class TrainingSession {
            <<record>>
            +id() String
            +maximumDurationMinutes() int
            +level() TrainingLevel
        }
        class TrainingProposal {
            <<record>>
            +id() String
            +dojoId() String
            +sessionId() String
            +durationMinutes() int
            +exercises() List~Exercise~
        }
        class Exercise {
            <<interface>>
            +durationMinutes() int
            +isIntensityAllowedFor(level) boolean
            +areWeaponsAvailableIn(dojo) boolean
        }
        class TechnicalExercise {
            <<record>>
            +durationMinutes() int
            +requiredWeapons() Set~Weapon~
            +areWeaponsAvailableIn(dojo) boolean
        }
        class PhysicalExercise {
            <<record>>
            +durationMinutes() int
            +intensity() ExerciseIntensity
            +isIntensityAllowedFor(level) boolean
        }
        class CombinedExercise {
            <<record>>
            +technicalExercise() TechnicalExercise
            +physicalExercise() PhysicalExercise
            +durationMinutes() int
            +isIntensityAllowedFor(level) boolean
            +areWeaponsAvailableIn(dojo) boolean
        }
        class UnbalancedCombinedExerciseException {
            <<exception>>
        }
        class TrainingLevel {
            <<enumeration>>
            BEGINNER
            INTERMEDIATE
            ADVANCED
            +allows(intensity) boolean
        }
        class ExerciseIntensity {
            <<enumeration>>
            LOW
            MEDIUM
            HIGH
        }
        class Weapon {
            <<record>>
            +name() String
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
            EXTERNAL_RESPONSE_INVALID
            AI_SERVICE_UNAVAILABLE
            COMBINED_EXERCISE_UNBALANCED
        }
    }

    namespace infrastructure_persistence {
        class InMemoryDojoRepository {
            -List~Dojo~ dojos
            +findAllInSelectionOrder() List~Dojo~
            +findById(dojoId) Optional~Dojo~
        }
        class InMemoryTrainingProposalRepository {
            -Map~String, TrainingProposal~ proposals
            +save(proposal) void
            +findById(proposalId) Optional~TrainingProposal~
        }
    }

    RequestAiProposalUseCase --> DojoRepository : consulta dojo y sesión
    RequestAiProposalUseCase --> AiProposalProvider : solicita respuesta IA
    RequestAiProposalUseCase --> RegisterProposalUseCase : delega registro
    RequestAiProposalUseCase ..> TrainingSession : valida duración disponible
    RequestAiProposalUseCase ..> Exercise : construye ejercicios desde JSON
    RequestAiProposalUseCase ..> RejectionReason : traduce errores de respuesta
    RequestAiProposalUseCase ..> UnbalancedCombinedExerciseException : captura y traduce

    RegisterProposalUseCase --> DojoRepository : consulta catálogo
    RegisterProposalUseCase --> TrainingProposalRepository : persiste propuesta
    RegisterProposalUseCase ..> RegistrationResult : devuelve resultado
    RegisterProposalUseCase ..> TrainingProposal : crea propuesta
    RegisterProposalUseCase ..> Exercise : valida polimórficamente

    RegistrationResult --> RejectionReason : motivo opcional
    Dojo "1" *-- "0..*" TrainingSession : sesiones programadas
    Dojo "1" o-- "0..*" Weapon : inventario disponible
    TrainingSession --> TrainingLevel : nivel asignado
    TrainingLevel ..> ExerciseIntensity : permite intensidad
    TrainingProposal "1" *-- "0..*" Exercise : ejercicios

    Exercise <|.. TechnicalExercise
    Exercise <|.. PhysicalExercise
    Exercise <|.. CombinedExercise
    TechnicalExercise --> "0..*" Weapon : requiere
    PhysicalExercise --> ExerciseIntensity : intensidad
    CombinedExercise "*" --> "1" TechnicalExercise : componente técnico
    CombinedExercise "*" --> "1" PhysicalExercise : componente físico
    CombinedExercise ..> UnbalancedCombinedExerciseException : lanza si incumple 40–60 %

    InMemoryDojoRepository ..|> DojoRepository
    InMemoryDojoRepository "1" o-- "0..*" Dojo : catálogo en memoria
    InMemoryTrainingProposalRepository ..|> TrainingProposalRepository
    InMemoryTrainingProposalRepository "1" o-- "0..*" TrainingProposal : propuestas en memoria
```

## Decisiones de diseño reflejadas

- **`CombinedExercise` es un `Exercise`:** implementa el mismo contrato polimórfico que los ejercicios técnico y físico. Por eso `RegisterProposalUseCase` no necesita conocer el tipo concreto ni incorporar condicionales `instanceof`.
- **`CombinedExercise` contiene dos componentes:** mantiene una referencia a un `TechnicalExercise` y otra a un `PhysicalExercise`. Se representan como asociaciones dirigidas, no como composición UML fuerte, porque el código garantiza las referencias y su inmutabilidad, pero no impone exclusividad ni un ciclo de vida independiente de los componentes.
- **Regla de equilibrio en el dominio:** el constructor de `CombinedExercise` exige que ambos componentes representen entre el 40 % y el 60 % de la duración combinada. Si no se cumple, lanza `UnbalancedCombinedExerciseException`; `RequestAiProposalUseCase` traduce esa excepción al rechazo `COMBINED_EXERCISE_UNBALANCED`.
- **Prioridad de validación:** `RequestAiProposalUseCase` comprueba primero la duración global y la estructura del JSON antes de construir los ejercicios. Así, los errores estructurales tienen prioridad sobre la regla de equilibrio. Una vez construidos, `RegisterProposalUseCase` reutiliza las validaciones polimórficas de intensidad y disponibilidad de armas.
- **Puerto de IA:** `AiProposalProvider` define la frontera de entrada para solicitar una propuesta. En `src/main` existe el puerto, pero no una implementación concreta de infraestructura del proveedor IA; las pruebas inyectan proveedores controlados mediante lambdas/stubs. Por eso no se dibuja un adaptador de IA inexistente.
- **Persistencia:** se conservan los adaptadores fake en memoria de los repositorios. Permiten verificar guardado, recuperación y ausencia de persistencia en rechazos, pero no representan una integración con base de datos real.

## Evolución del diseño y trazabilidad

| Estado anterior → estado nuevo | Cambio real reflejado | Prueba o escenario que lo motivó | Riesgo comprobado |
|---|---|---|---|
| [`6081e7c`](https://github.com/javiersanchezdolera777-blip/CalSo-JSD-DSC/commit/6081e7c) → [`7fb2e1e`](https://github.com/javiersanchezdolera777-blip/CalSo-JSD-DSC/commit/7fb2e1e) | Se incorporan `AiProposalProvider` y `RequestAiProposalUseCase`; la solicitud IA queda separada del registro existente. | `ae8c59e` (JUnit inicial) y `BDD-06`. | La respuesta externa se solicita para el dojo y sesión elegidos y la propuesta aceptada conserva sus identificadores al recuperarse. |
| [`bc6cefb`](https://github.com/javiersanchezdolera777-blip/CalSo-JSD-DSC/commit/bc6cefb) → [`2d95b12`](https://github.com/javiersanchezdolera777-blip/CalSo-JSD-DSC/commit/2d95b12) | Se introduce `CombinedExercise` mediante composición de los componentes técnico y físico e implementación del contrato `Exercise`. | Prueba de composición y contrato de `CombinedExercise`; `BDD-10`. | El combinado puede tratarse polimórficamente y no obliga a modificar `RegisterProposalUseCase`. |
| [`0d39c01`](https://github.com/javiersanchezdolera777-blip/CalSo-JSD-DSC/commit/0d39c01) → [`5bf2f46`](https://github.com/javiersanchezdolera777-blip/CalSo-JSD-DSC/commit/5bf2f46) | `RequestAiProposalUseCase` interpreta el tipo `COMBINED` de la respuesta JSON y construye ambos componentes. | `RequestAiProposalUseCaseTest` y `BDD-10`. | La respuesta combinada válida se convierte en un ejercicio recuperable dentro de la propuesta registrada. |
| [`7519ee8`](https://github.com/javiersanchezdolera777-blip/CalSo-JSD-DSC/commit/7519ee8) → [`9291121`](https://github.com/javiersanchezdolera777-blip/CalSo-JSD-DSC/commit/9291121) | Se incorpora al constructor de `CombinedExercise` la regla de equilibrio 40–60 % y la excepción específica. | `CombinedExerciseTest`: 15/15, 12/18 y 18/12 aceptados; 11/19 y 19/11 rechazados. | Se comprueban ambos límites, los valores interiores y los dos desequilibrios simétricos. |
| [`513562d`](https://github.com/javiersanchezdolera777-blip/CalSo-JSD-DSC/commit/513562d) → [`122e3d1`](https://github.com/javiersanchezdolera777-blip/CalSo-JSD-DSC/commit/122e3d1) | El caso de uso traduce `UnbalancedCombinedExerciseException` al rechazo controlado `COMBINED_EXERCISE_UNBALANCED`. | JUnit de rechazo controlado y `BDD-13d`. | Un combinado desequilibrado no se registra y no escapa como excepción inesperada al consumidor. |
| [`2020968`](https://github.com/javiersanchezdolera777-blip/CalSo-JSD-DSC/commit/2020968) → [`2699471`](https://github.com/javiersanchezdolera777-blip/CalSo-JSD-DSC/commit/2699471) | Se valida la estructura del JSON antes de construir los combinados, respetando la prioridad de las validaciones. | `RequestAiProposalUseCaseTest` y `CombinedExerciseTest`. | Una duración global excesiva, una suma incoherente o una duración de componente no positiva prevalecen sobre el desequilibrio 40–60 %. |

**Estado de pruebas del corte:** en `2699471`, la ejecución local de `mvn -f P4/pom.xml clean verify` registró 104 pruebas (83 JUnit y 21 Cucumber), con 0 fallos, 0 errores y 0 omitidas. Este resultado corresponde al estado de código representado por el hash indicado; no implica todavía una ejecución de CI ni una aprobación de la Pull Request.
