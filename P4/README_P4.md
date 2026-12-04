# P4 · Entrega de ATDD, TDD y pruebas orientadas a objetos

> **Plantilla de alumnado.** Sustituir los textos `[...]`, eliminar instrucciones auxiliares y conservar enlaces verificables. No copiar ejemplos de commits como si fueran propios. Este README se ubicará en `P4/README_P4.md` dentro del repositorio del grupo. Los enlaces a vídeos serán externos al repositorio.

## 1. Grupo, repositorio y estado

| Campo                              | Información                                                                                       |
| ---------------------------------- | ------------------------------------------------------------------------------------------------- |
| Integrantes                        | Javier Sánchez Dólera, GitHub: javiersanchezdolera777-blip<br>Diego Sánchez Cano, GitHub: deknito |
| Repositorio                        | https://github.com/javiersanchezdolera777-blip/CalSo-JSD-DSC                                      |
| Rama de integración / commit final | [main o rama / hash / URL permanente]                                                             |
| Ruta de proyecto Maven             | `P4/`                                                                                             |
| Fecha y versión de entrega         | [Fecha, hash]                                                                                     |
| Resultados de ejecución final      | [Tests JUnit: N; escenarios Cucumber: N; fallos: N; omitidos: N]                                  |
| Workflow GitHub Actions            | [URL de ejecución final]                                                                          |
| SonarQube / Quality Gate CalSo     | [URL, estado, fecha]                                                                              |

**Resumen de lo entregado (máximo 100 palabras):** [qué historias y escenarios se han realizado, qué limitaciones quedan y qué decisiones son relevantes].

## 2. Plan de trabajo y dependencias

| Incremento / HU / escenario                                    | Responsable           | Revisor               | Dependencia y condición de inicio     | Rama / PR           | Estado                                         |
| -------------------------------------------------------------- | --------------------- | --------------------- | ------------------------------------- | ------------------- | ---------------------------------------------- |
| **Etapa 1: alumno 1, HU-01 y HU-02 hasta BDD-05d**             | Javier Sánchez Dólera | Diego Sánchez Cano    | Proyecto base compila                 | p4-etapa1-hu01-hu02 | Completada: HU-01 y HU-02 GREEN + UML HU-01/02 |
| **Etapa 2: alumno 2, HU-03 BDD-06–09, 10–12 y 13d**            | Diego Sánchez Cano    | Javier Sánchez Dólera | **Commit GREEN integrado de etapa 1** | [PR final]          | Lista para relevo                              |
| **HU-03: límites 15/15, 12/18, 18/12, 11/19 y 19/11 en JUnit** | Diego Sánchez Cano    | Javier Sánchez Dólera | Dominio combinado                     | [tests/commits]     | Lista para relevo                              |

**Commit obligatorio de relevo de la etapa 1:** [HASH y URL tras el push de cierre de Etapa 1]. **Ejecución de regresión en ese commit:** [URL de GitHub Actions]. **UML de HU-02:** [`docs/uml/uml-hu02.md`](docs/uml/uml-hu02.md) ([`bd82494`](https://github.com/javiersanchezdolera777-blip/CalSo-JSD-DSC/commit/bd82494)). La etapa 2 comienza a partir de este commit integrado en verde.

**Incidencias de coordinación:** sin bloqueos de coordinación en la etapa 1; pactamos en dejar la interfaz `Exercise` con contrato polimórfico (`isIntensityAllowedFor`, `areWeaponsAvailableIn`) y el orden de validación documentado para que Diego pueda incorporar `CombinedExercise` en HU-03 sin modificar la lógica de `RegisterProposalUseCase` que hice yo.

## 3. Política de commits y técnica elegida de auditoría

**Técnica elegida:** historial lineal de hitos por escenario en rama de etapa + tabla de hashes permanentes verificables en GitHub.

**Política adoptada antes del trabajo:**

1. **Granularidad:** cada cambio de fase (especificación ATDD, prueba unitaria RED, implementación mínima GREEN, refactorización y cierre ATDD) se registra en un commit independiente y comprobable. Nunca se mezclan el test RED y la implementación GREEN en el mismo commit.
2. **Mensajes:** se usa `TIPO HU-XX BDD-YY: descripción en español` con los tipos `ATDD-TEST`, `ATDD-FEAT`, `TDD-TEST`, `TDD-FEAT` y `TDD-REFACTOR` (y `BDD-YY+BDD-ZZ` si agrupa varios escenarios). Para cambios solo de documentación y diagramas UML fuera del ciclo de código usamos el prefijo `DOCS`. Ejemplo: [`4b396ce`](https://github.com/javiersanchezdolera777-blip/CalSo-JSD-DSC/commit/4b396ce).
3. **RED auténtico:** toda prueba unitaria JUnit se escribe y ejecuta antes del código de producción, distinguiendo explícitamente entre fallo de compilación por API aún inexistente (como [`c478a16`](https://github.com/javiersanchezdolera777-blip/CalSo-JSD-DSC/commit/c478a16), [`184a207`](https://github.com/javiersanchezdolera777-blip/CalSo-JSD-DSC/commit/184a207), [`4400b53`](https://github.com/javiersanchezdolera777-blip/CalSo-JSD-DSC/commit/4400b53)) y fallo de aserción lógica ([`4b396ce`](https://github.com/javiersanchezdolera777-blip/CalSo-JSD-DSC/commit/4b396ce)). Nunca se confunde un error de entorno con un RED ni se fuerza a fallar una prueba que ya pasa.
4. **GREEN mínimo:** se implementa únicamente el código necesario para pasar el test en rojo y se verifica la regresión unitaria (con `mvn -f P4/pom.xml test -Dtest='!Hu01AcceptanceSuiteTest'`) antes de commitear solo producción (ej: [`18077b1`](https://github.com/javiersanchezdolera777-blip/CalSo-JSD-DSC/commit/18077b1), [`551b9a1`](https://github.com/javiersanchezdolera777-blip/CalSo-JSD-DSC/commit/551b9a1), [`6ebc8f1`](https://github.com/javiersanchezdolera777-blip/CalSo-JSD-DSC/commit/6ebc8f1), [`2a1ddde`](https://github.com/javiersanchezdolera777-blip/CalSo-JSD-DSC/commit/2a1ddde)).
5. **REFACTOR:** solo se refactoriza partiendo de GREEN, pudiendo actualizar juntos código y pruebas cuando evoluciona un contrato interno (ej: [`d83b327`](https://github.com/javiersanchezdolera777-blip/CalSo-JSD-DSC/commit/d83b327), donde se unifica `RegisterProposalUseCase.register(...)` devolviendo `RegistrationResult` y extraemos `@BeforeEach` en los tests), confirmando que toda la regresión permanece en verde sin añadir comportamiento nuevo.
6. **ATDD exterior:** cada grupo de escenarios arranca con `.feature` en estado `undefined` ([`6d082af`](https://github.com/javiersanchezdolera777-blip/CalSo-JSD-DSC/commit/6d082af), [`160a2c6`](https://github.com/javiersanchezdolera777-blip/CalSo-JSD-DSC/commit/160a2c6)) y/o glue `pending` ([`baf72f7`](https://github.com/javiersanchezdolera777-blip/CalSo-JSD-DSC/commit/baf72f7)), registrados como `ATDD-TEST` (evidencia ATDD inicial, no RED de lógica). El ciclo se cierra en `ATDD-FEAT` ([`b730bd1`](https://github.com/javiersanchezdolera777-blip/CalSo-JSD-DSC/commit/b730bd1), [`43f5eae`](https://github.com/javiersanchezdolera777-blip/CalSo-JSD-DSC/commit/43f5eae)) cuando todos los `Then` reales pasan en verde junto con la regresión completa y CI.
7. **Conservación y auditoría:** está prohibido hacer `squash`, `rebase` o `commit --amend` sobre commits ya registrados en las ramas de etapa. Todo lo podemos inspeccionar mediante `git show HASH`, `git diff HASH_A HASH_B`, PR de relevo en GitHub y reportes Surefire/JaCoCo/Actions.
8. **Excepciones a la política:** ninguna.

**Ejemplo real explicado:** en [`4b396ce`](https://github.com/javiersanchezdolera777-blip/CalSo-JSD-DSC/commit/4b396ce) (`TDD-TEST HU-01 BDD-03`) se añade un test JUnit que exige rechazar una propuesta de 0 minutos sin persistirla; el proyecto compila, pero falla por `AssertionFailedError` porque la condición previa solo comprobaba el límite superior (`<= 60`). En el commit siguiente, [`6ebc8f1`](https://github.com/javiersanchezdolera777-blip/CalSo-JSD-DSC/commit/6ebc8f1) (`TDD-FEAT HU-01 BDD-03`), hemos añadido exclusivamente `durationMinutes > 0` en `RegisterProposalUseCase`, logrando el GREEN mínimo y pasando los 46 tests unitarios en verde.

**Ejemplos reales de la nomenclatura en el repositorio:**

```text
6d082af ATDD-TEST HU-01 BDD-01a: definir escenario y suite de aceptación
4b396ce TDD-TEST HU-01 BDD-03: exigir rechazo de una duración cero sin registro
6ebc8f1 TDD-FEAT HU-01 BDD-03: impedir el registro de duración cero
d83b327 TDD-REFACTOR HU-01: unificar contrato de registro con RegistrationResult y limpiar tests
43f5eae ATDD-FEAT HU-01 BDD-02+BDD-02b+BDD-03: verificar rechazos y motivos mediante Cucumber
```

Los commits se realizan **tras ejecutar la prueba y antes de cambiar de fase**. Un `undefined/pending` es evidencia ATDD inicial, no RED de lógica; una prueba ya verde no se fuerza a fallar. En REFACTOR se pueden actualizar juntos código y pruebas cuando evolucione un contrato interno, preservando los resultados pactados.

## 4. Reglas de negocio y especificación ATDD

| Regla                                                                                       | HU    | Escenario BDD y feature                                                                                                                      | Datos representativos/límites                                                                            | Resultado observable acordado                                                                  | Estado |
| ------------------------------------------------------------------------------------------- | ----- | -------------------------------------------------------------------------------------------------------------------------------------------- | -------------------------------------------------------------------------------------------------------- | ---------------------------------------------------------------------------------------------- | ------ |
| RG-01: Propuesta dentro de la duración máxima de la sesión (`1 <= duracion <= max`)         | HU-01 | `BDD-01a`, `BDD-01b`, `BDD-01c`, `BDD-01d` en [`hu01-register-proposal.feature`](src/test/resources/features/hu01-register-proposal.feature) | `DOJO-01` / `SES-001` (60 min): `PROP-001` (45), `PROP-004` (59), `PROP-005` (60), `PROP-006` (1)        | Propuesta aceptada y recuperable con su duración, `dojoId` y `sessionId`                       | GREEN  |
| RG-02: Rechazo si la duración supera el máximo disponible de la sesión                      | HU-01 | `BDD-02`, `BDD-02b` en [`hu01-register-proposal.feature`](src/test/resources/features/hu01-register-proposal.feature)                        | `PROP-002` (75 min) y `PROP-007` (61 min, límite +1)                                                     | Rechazada con motivo `PROPOSAL_EXCEEDS_AVAILABLE_DURATION` y no registrada en repositorio      | GREEN  |
| RG-03: Rechazo si la duración propuesta es nula (`<= 0`)                                    | HU-01 | `BDD-03` en [`hu01-register-proposal.feature`](src/test/resources/features/hu01-register-proposal.feature)                                   | `PROP-003` (0 min)                                                                                       | Rechazada con motivo `INVALID_PROPOSAL_DURATION` y no registrada en repositorio                | GREEN  |
| RG-04: Propuesta detallada válida con ejercicios técnicos y físicos                         | HU-02 | `BDD-05a` en [`hu02-detailed-proposal.feature`](src/test/resources/features/hu02-detailed-proposal.feature)                                  | `PROP-MIX-005A` (45 min): `TECHNICAL` 25 min (`BO`) + `PHYSICAL` 20 min (`LOW`) en `DOJO-01`/`SES-001`   | Propuesta aceptada y recuperable con 45 min, 2 ejercicios exactos, `dojoId` y `sessionId`      | GREEN  |
| RG-05: Rechazo si una propuesta detallada no contiene ejercicios                            | HU-02 | `BDD-05c` en [`hu02-detailed-proposal.feature`](src/test/resources/features/hu02-detailed-proposal.feature)                                  | `PROP-MIX-005C` (45 min) con lista de ejercicios vacía                                                   | Rechazada con motivo `EXERCISES_REQUIRED` y no registrada en repositorio                       | GREEN  |
| RG-06: Rechazo si algún ejercicio tiene duración nula o negativa (`<= 0`)                   | HU-02 | `BDD-05d` en [`hu02-detailed-proposal.feature`](src/test/resources/features/hu02-detailed-proposal.feature)                                  | `PROP-MIX-005D` (`TECHNICAL` 0 min + `PHYSICAL` 45 min); duración negativa (`-5` min) cubierta en JUnit  | Rechazada con motivo `INVALID_EXERCISE_DURATION` y no registrada en repositorio                | GREEN  |
| RG-07: Rechazo si la suma de duraciones de los ejercicios no coincide con la declarada      | HU-02 | `BDD-05b` en [`hu02-detailed-proposal.feature`](src/test/resources/features/hu02-detailed-proposal.feature)                                  | `PROP-MIX-005B` (declarados 50 min; ejercicios 25 + 20 = 45 min)                                         | Rechazada con motivo `EXERCISE_DURATION_MISMATCH` y no registrada en repositorio               | GREEN  |
| RG-08: Rechazo si un ejercicio técnico requiere un arma no disponible en el dojo            | HU-02 | `BDD-04` en [`hu02-detailed-proposal.feature`](src/test/resources/features/hu02-detailed-proposal.feature)                                   | `PROP-TEC-004` (45 min, `NUNCHAKU`) en `DOJO-01` (solo dispone de `BO` y `KATANA`)                       | Rechazada con motivo `REQUIRED_WEAPON_UNAVAILABLE` y no registrada en repositorio              | GREEN  |
| RG-09: Rechazo si un ejercicio físico supera la intensidad permitida para el nivel          | HU-02 | `BDD-05` en [`hu02-detailed-proposal.feature`](src/test/resources/features/hu02-detailed-proposal.feature)                                   | `PROP-FIS-005` (45 min, `PHYSICAL` `HIGH`) en `SES-001` (`BEGINNER`, solo admite `LOW`)                  | Rechazada con motivo `INTENSITY_NOT_ALLOWED` y no registrada en repositorio                    | GREEN  |

**Acuerdos y dudas:**
- En HU-01 agrupamos `BDD-01a–d` en un `Scenario Outline` (`Examples: valid durations`) y `BDD-02`/`BDD-02b` en otro (`Examples: exceeded durations`) porque comparten pasos y regla de negocio, asignando un título distinto a cada tabla `Examples:` para evitar colisiones de nombres en Maven Surefire.
- `BDD-03` se mantuvo como `Scenario` independiente para diferenciar explícitamente `INVALID_PROPOSAL_DURATION` frente al exceso de duración.
- En HU-02 creamos un segundo feature (`hu02-detailed-proposal.feature`) ejecutado dentro de la misma suite Cucumber y reutilizando el glue de `RegisterProposalSteps` con `DataTable` para las listas de ejercicios.
- Se fijó un orden determinista de validación cuando concurren varios errores: duración global → lista no vacía → duración individual positiva → suma coherente → intensidad permitida → disponibilidad de armas. La prioridad de **intensidad frente a armas**, las duraciones negativas (`-5` min) y la matriz completa de niveles (`BEGINNER`, `INTERMEDIATE`, `ADVANCED`) se verifican en JUnit (`RegisterProposalUseCaseTest` y `ExerciseDomainTest`).

## 5. Auditoría del escenario intermedio de cada participante

**Alumno 1:** seleccionar un escenario significativo de HU-02. **Alumno 2:** seleccionar uno de HU-03, preferentemente BDD-13d, que exige introducir una nueva regla de dominio; ninguno presenta únicamente el laboratorio guiado ni una variante que ya pase sin desarrollo. Cada persona debe aportar commits y vídeo verificables de su etapa. Se evaluará con vídeo individual y commits auténticos.

### Participante A — Javier Sánchez Dólera

- **HU, escenario y regla:** HU-02, escenario `BDD-05` (`RG-09`: rechazo por intensidad física no permitida para el nivel de la sesión → `INTENSITY_NOT_ALLOWED`) y regla de prioridad intensidad frente a armas (`CA-02.1c`).
- **Por qué es intermedio y significativo:** introduce una nueva regla de dominio dependiente del nivel de la sesión (`TrainingLevel` vs. `ExerciseIntensity`), obliga a resolver una prioridad explícita cuando concurren errores de armas e intensidad y motiva el refactor polimórfico (`TDD-REFACTOR`) para eliminar los `instanceof` de `RegisterProposalUseCase` y mover las validaciones al dominio (`Exercise` y `TrainingLevel`).
- **Vídeo individual:** [URL]
- **Rama, PR y revisión:** rama `p4-etapa1-hu01-hu02`, PR de relevo revisado por Diego Sánchez Cano ([URL del PR]).

| Hito | Commit/URL permanente | Test o archivo | Ejecución y resultado observable | Minuto del vídeo |
|---|---|---|---|---|
| ATDD-TEST: feature + Cucumber inicial | [`3cd3c56`](https://github.com/javiersanchezdolera777-blip/CalSo-JSD-DSC/commit/3cd3c56) | `P4/src/test/resources/features/hu02-detailed-proposal.feature` (`BDD-05`) | **RED real de aceptación:** los pasos Gherkin ya existían en `RegisterProposalSteps`; `mvn -f P4/pom.xml test` dio `Tests run: 68, Failures: 1, Errors: 0` (`assertFalse` falló porque la propuesta `PROP-FIS-005` aún se aceptaba) | [mm:ss] |
| TDD-TEST: primer JUnit RED | [`dde672a`](https://github.com/javiersanchezdolera777-blip/CalSo-JSD-DSC/commit/dde672a) | `RegisterProposalUseCaseTest` (`testGivenPhysicalExerciseWithDisallowedIntensityForBeginnerWhenRegisterThenRejected`) | **RED de compilación:** `cannot find symbol: variable INTENSITY_NOT_ALLOWED` en `RejectionReason` | [mm:ss] |
| TDD-FEAT: GREEN mínimo | [`66f0c4c`](https://github.com/javiersanchezdolera777-blip/CalSo-JSD-DSC/commit/66f0c4c) | `RejectionReason.java`, `RegisterProposalUseCase.java` | **GREEN mínimo:** 56 unitarios en verde y 69 pruebas totales (incluyendo `BDD-05` en Cucumber) sin fallos | [mm:ss] |
| TDD-TEST / TDD-FEAT: segundo microciclo (prioridad intensidad → armas) | [`13e3a28`](https://github.com/javiersanchezdolera777-blip/CalSo-JSD-DSC/commit/13e3a28) → [`ab1d9b0`](https://github.com/javiersanchezdolera777-blip/CalSo-JSD-DSC/commit/ab1d9b0) | `RegisterProposalUseCaseTest` (`testGivenUnavailableWeaponAndDisallowedIntensityWhenRegisterThenIntensityTakesPriority`) y `RegisterProposalUseCase.java` | **RED de aserción lógica** en `13e3a28` (`AssertionFailedError`: esperado `INTENSITY_NOT_ALLOWED`, obtenido `REQUIRED_WEAPON_UNAVAILABLE` al validar en un único bucle) → **GREEN mínimo** en `ab1d9b0` (57 unitarios / 70 totales en verde) | [mm:ss] |
| TDD-REFACTOR | [`7f2d79e`](https://github.com/javiersanchezdolera777-blip/CalSo-JSD-DSC/commit/7f2d79e) | `TrainingLevel.java`, `Exercise.java`, `TechnicalExercise.java`, `PhysicalExercise.java`, `RegisterProposalUseCase.java` | **Comportamiento conservado (70/70 GREEN):** se eliminan los `instanceof` en el caso de uso delegando `isIntensityAllowedFor` y `areWeaponsAvailableIn` a `Exercise` y `allows(...)` a `TrainingLevel`, y se elimina la duplicación de validación de duración global | [mm:ss] |
| Pruebas de clase, contrato, colaboración | [`6081e7c`](https://github.com/javiersanchezdolera777-blip/CalSo-JSD-DSC/commit/6081e7c) | `ExerciseDomainTest.java` | **76/76 GREEN (63 JUnit + 13 Cucumber):** valida la matriz completa de niveles (`BEGINNER`, `INTERMEDIATE`, `ADVANCED`), el contrato polimórfico de `Exercise` y las invariantes no nulas de los constructores | [mm:ss] |
| ATDD-FEAT: Cucumber final y regresión | [`66f0c4c`](https://github.com/javiersanchezdolera777-blip/CalSo-JSD-DSC/commit/66f0c4c) / [`6081e7c`](https://github.com/javiersanchezdolera777-blip/CalSo-JSD-DSC/commit/6081e7c) | `RegisterProposalSteps.java` + `hu01-register-proposal.feature` + `hu02-detailed-proposal.feature` | Todos los `Then` reales en verde sin pasos vacíos ni `pending` (no requirió commit adicional de glue porque los pasos ya estaban implementados); regresión final de **76 pruebas** (63 JUnit + 7 escenarios HU-01 + 6 escenarios HU-02), 0 fallos, 0 errores | [mm:ss] |
| CI final | [URL de GitHub Actions tras push de Etapa 1] | `.github/workflows/` (`mvn -f P4/pom.xml clean verify`) | [Estado y fecha tras push] | [mm:ss] |

**Qué hizo emerger el diseño:** al principio, en `66f0c4c` y `ab1d9b0`, el caso de uso resolvía armas e intensidad con `instanceof` sobre `TechnicalExercise` y `PhysicalExercise`. El segundo microciclo (prioridad) dejó claro que ese acoplamiento empeoraba con cada tipo nuevo de ejercicio, lo que motivó `7f2d79e`: mover la matriz de intensidades a `TrainingLevel.allows(...)` y definir en `Exercise` dos métodos polimórficos con implementación por defecto (`isIntensityAllowedFor` y `areWeaponsAvailableIn`). Así `RegisterProposalUseCase` solo conoce la interfaz `Exercise` y los repositorios fake en memoria (`InMemoryDojoRepository`, `InMemoryTrainingProposalRepository`), que verifican recuperación real y ausencia de guardado en rechazos pero no demuestran persistencia ni concurrencia en base de datos real.

### Participante B — Diego Sánchez Cano

- **HU, escenario y regla:** [...]
- **Por qué es intermedio y significativo:** [...]
- **Vídeo individual:** [URL externa].
- **Rama, PR y revisión:** [...]

| Hito | Commit/URL permanente | Test o archivo | Ejecución y resultado observable | Minuto del vídeo |
|---|---|---|---|---|
| Contrato/feature + Cucumber inicial | [...] | [...] | [...] | [...] |
| Primer JUnit RED | [...] | [...] | [...] | [...] |
| GREEN mínimo | [...] | [...] | [...] | [...] |
| TDD-REFACTOR (si hubo) / pruebas OO | [...] | [...] | [...] | [...] |
| ATDD-FEAT: Cucumber final + regresión | [...] | [...] | [...] | [...] |
| CI final | [...] | [...] | [...] | [...] |

**Qué hizo emerger el diseño:** [...]

## 6. UML: evolución real y decisiones OO

**Fuente de los diagramas:** diagramas de clases en formato Mermaid (`classDiagram`) almacenados en `P4/docs/uml/`, renderizables directamente en GitHub.

| Corte UML  | Ruta del diagrama                              | Hash real del estado representado                                                        | Nuevas clases y relaciones relevantes                                                                                                                                                                                                                     | Test/escenario que motivó el cambio                                                                                                                                                                                                  |
| ---------- | ---------------------------------------------- | ---------------------------------------------------------------------------------------- | --------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | ------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------ |
| Tras HU-01 | [`docs/uml/uml-hu01.md`](docs/uml/uml-hu01.md) | [`43f5eae`](https://github.com/javiersanchezdolera777-blip/CalSo-JSD-DSC/commit/43f5eae) | `RegisterProposalUseCase`, `RegistrationResult`, `TrainingProposal`, `RejectionReason`, puerto `TrainingProposalRepository` y adaptador `InMemoryTrainingProposalRepository`; el caso de uso colabora con `DojoRepository` y `TrainingProposalRepository` | `BDD-01a` (registro y recuperación con `dojoId`/`sessionId`), `BDD-02`/`BDD-02b`/`BDD-03` (motivos explícitos de rechazo) y refactorización [`d83b327`](https://github.com/javiersanchezdolera777-blip/CalSo-JSD-DSC/commit/d83b327) |
| Tras HU-02 | [`docs/uml/uml-hu02.md`](docs/uml/uml-hu02.md) | [`6081e7c`](https://github.com/javiersanchezdolera777-blip/CalSo-JSD-DSC/commit/6081e7c) | Interfaz `Exercise` (`isIntensityAllowedFor`, `areWeaponsAvailableIn`), implementaciones `TechnicalExercise` y `PhysicalExercise`, `ExerciseIntensity`, `Weapon` y `TrainingLevel.allows(...)`; `TrainingProposal` compone `List<Exercise>` y `RegisterProposalUseCase` valida polimórficamente sin `instanceof` | `BDD-05a`–`BDD-05d` (estructura y duraciones), `BDD-04` (armas), `BDD-05` + prioridad ([`13e3a28`](https://github.com/javiersanchezdolera777-blip/CalSo-JSD-DSC/commit/13e3a28)/[`ab1d9b0`](https://github.com/javiersanchezdolera777-blip/CalSo-JSD-DSC/commit/ab1d9b0)), refactor polimórfico [`7f2d79e`](https://github.com/javiersanchezdolera777-blip/CalSo-JSD-DSC/commit/7f2d79e) y contrato en `ExerciseDomainTest` ([`6081e7c`](https://github.com/javiersanchezdolera777-blip/CalSo-JSD-DSC/commit/6081e7c)) |
| Tras HU-03 | [pendiente Etapa 2]                            | [pendiente Etapa 2]                                                                      | [pendiente Etapa 2]                                                                                                                                                                                                                                       | [pendiente Etapa 2]                                                                                                                                                                                                                  |

**Cambio explicado en el vídeo:** evolución desde `uml-hu01.md` ([`43f5eae`](https://github.com/javiersanchezdolera777-blip/CalSo-JSD-DSC/commit/43f5eae)) hasta `uml-hu02.md` ([`6081e7c`](https://github.com/javiersanchezdolera777-blip/CalSo-JSD-DSC/commit/6081e7c)). En [`7f2d79e`](https://github.com/javiersanchezdolera777-blip/CalSo-JSD-DSC/commit/7f2d79e) se traslada la validación de intensidad y armas desde `RegisterProposalUseCase` (que usaba `instanceof`) hacia `TrainingLevel.allows(...)` y el contrato polimórfico `Exercise`, manteniendo el caso de uso desacoplado de los tipos concretos y protegido por `RegisterProposalUseCaseTest` y `ExerciseDomainTest`.

**Decisiones sobre herencia/composición:** `Exercise` se define como interfaz con métodos por defecto (`isIntensityAllowedFor`, `areWeaponsAvailableIn`) implementada por los `record` inmutables `TechnicalExercise` y `PhysicalExercise`, verificados por sustitución a través de la interfaz `Exercise` en `ExerciseDomainTest`. `TrainingProposal` compone `List<Exercise>` mediante copia inmutable. Este diseño deja preparado el contrato para que en HU-03 un ejercicio combinado pueda implementar `Exercise` mediante composición de sus bloques sin recurrir a herencia múltiple ni modificar `RegisterProposalUseCase`.

## 7. Dobles de prueba y colaboración

| Dependencia                           | Puerto / límite                                 | Prueba y objetivo                                                                                                                                                                                                                  | Doble usado (stub / mock / fake)                                                                    | Qué garantiza / qué NO demuestra                                                                                                                                                           | Test/commit                                                                                                                                                                                                                                                                                                                                                                                                                                                                                      |
| ------------------------------------- | ----------------------------------------------- | ---------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | --------------------------------------------------------------------------------------------------- | ------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------ | ------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------ |
| Persistencia de catálogo y propuestas | `DojoRepository` y `TrainingProposalRepository` | `RegisterProposalUseCaseTest`, `ExerciseDomainTest` y `Hu01AcceptanceSuiteTest` (HU-01 + HU-02): verificar aceptación, recuperación íntegra (`id`, `dojoId`, `sessionId`, `durationMinutes`, `exercises`) y no guardado en rechazos | **Fake con estado** (`InMemoryDojoRepository` y `InMemoryTrainingProposalRepository` con `HashMap`) | Garantiza almacenamiento y recuperación real del estado y confirma que los rechazos no persisten datos. **No** demuestra persistencia en base de datos real, concurrencia ni transacciones | `RegisterProposalUseCaseTest` ([`551b9a1`](https://github.com/javiersanchezdolera777-blip/CalSo-JSD-DSC/commit/551b9a1), [`0bb4fd1`](https://github.com/javiersanchezdolera777-blip/CalSo-JSD-DSC/commit/0bb4fd1), [`66f0c4c`](https://github.com/javiersanchezdolera777-blip/CalSo-JSD-DSC/commit/66f0c4c)) y `RegisterProposalSteps` ([`43f5eae`](https://github.com/javiersanchezdolera777-blip/CalSo-JSD-DSC/commit/43f5eae), [`0116de9`](https://github.com/javiersanchezdolera777-blip/CalSo-JSD-DSC/commit/0116de9), [`fddb156`](https://github.com/javiersanchezdolera777-blip/CalSo-JSD-DSC/commit/fddb156)) |
| Proveedor IA                          | [pendiente HU-03]                               | [pendiente HU-03]                                                                                                                                                                                                                  | [pendiente HU-03]                                                                                   | [pendiente HU-03]                                                                                                                                                                          | [pendiente HU-03]                                                                                                                                                                                                                                                                                                                                                                                                                                                                                |

**Aceptación integrada:** tanto en HU-01 como en HU-02, `RegisterProposalUseCaseTest` y la suite Cucumber ejecutan el agregado real `Dojo`/`TrainingSession` y las implementaciones reales de `Exercise` a través de `RegisterProposalUseCase` junto a los repositorios fake en memoria. En todos los escenarios de rechazo (`BDD-02`, `BDD-02b`, `BDD-03`, `BDD-04`, `BDD-05`, `BDD-05b`, `BDD-05c`, `BDD-05d`) se verifica explícitamente con `proposalRepository.findById(...).isEmpty()` que la propuesta rechazada **no se guarda**; en `BDD-01a–d` y `BDD-05a` se recupera la entidad almacenada y se comprueban sus atributos y ejercicios reales en lugar de limitarse a verificar una invocación a `save(...)`.

## 8. Ejecución y evaluación de calidad final

**Cómo reproducir la entrega**, desde raíz del repositorio:

```powershell
mvn -f P4/pom.xml clean verify
```

Comandos verificados desde la raíz del repositorio (en Git Bash usar comillas simples para evitar expansión de `!`):

```bash
# Compilación, JUnit, Cucumber y reporte JaCoCo completo
mvn -f P4/pom.xml clean verify

# Solo tests unitarios JUnit (excluyendo la suite de aceptación de HU-01)
mvn -f P4/pom.xml test -Dtest='!Hu01AcceptanceSuiteTest'

# Solo una clase concreta de tests unitarios o la suite de aceptación
mvn -f P4/pom.xml test -Dtest=RegisterProposalUseCaseTest
mvn -f P4/pom.xml test -Dtest=Hu01AcceptanceSuiteTest
```

En Eclipse, cualquier clase de test o suite (`Hu01AcceptanceSuiteTest`, `RegisterProposalUseCaseTest`) puede ejecutarse también con clic derecho → **Run As → JUnit Test**, y la verificación completa mediante **Run As → Maven build...** con el objetivo `clean verify` sobre `P4/pom.xml`.

| Métrica / resultado                                           | Valor real y alcance | Fuente, fecha, commit     | Interpretación crítica / riesgo | Decisión / cambio y reevaluación |
| ------------------------------------------------------------- | -------------------- | ------------------------- | ------------------------------- | -------------------------------- |
| JUnit: ejecutados, errores, omitidos                          | [...]                | [Surefire/Actions]        | [...]                           | [...]                            |
| Cucumber: escenarios ejecutados, fallos y pending             | [...]                | [reporte/Actions]         | [...]                           | [...]                            |
| JaCoCo líneas / ramas (código nuevo y total, si distinguible) | [...]                | [reporte y alcance]       | [...]                           | [...]                            |
| Quality Gate CalSo                                            | [...]                | [SonarQube URL/fecha]     | [...]                           | [...]                            |
| Bugs / vulnerabilidades / smells significativos               | [...]                | [regla, clase, severidad] | [...]                           | [...]                            |
| Duplicación / complejidad / mantenibilidad                    | [...]                | [informe y alcance]       | [...]                           | [...]                            |
| Hallazgo analizado antes y después                            | [...]                | [dos enlaces/resultados]  | [...]                           | [...]                            |

**Análisis final (150–250 palabras):** [escoger uno o dos resultados realmente significativos, por qué importan, qué se hizo o por qué no se modificó, resultado de regresión; reconocer que cobertura alta o Quality Gate verde no garantizan ausencia de errores. No inventar métricas no disponibles].

## 9. Evidencias y comprobación de entrega

- [ ] Enlaces de vídeo **individual** accesibles, con escenario, voz en tiempo real sincronizada con la interacción, pantalla/cursor legibles y duración máxima.
- [ ] Política de commits y técnica de auditoría descritas.
- [ ] Regresión final con tests JUnit y escenarios Cucumber reales; ningún Then vacío ni PENDING final.
- [ ] Tres versiones UML fieles a commits históricos y decisiones justificados.
- [ ] Documentación del uso de stubs/mocks/fakes y pruebas integradas.
- [ ] CI, JaCoCo y SonarQube enlazados y analizados críticamente.
- [ ] Incidencias, limitaciones y pendientes declarados.

**Nota:** no se valorará la cantidad de commits ni el número de clases por sí mismos; se evaluará la técnica, su aplicación reproducible, la calidad de las pruebas, la evolución del diseño y el análisis fundamentado de la calidad.
