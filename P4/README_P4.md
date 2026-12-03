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

| Incremento / HU / escenario                                    | Responsable           | Revisor               | Dependencia y condición de inicio     | Rama / PR           | Estado                            |
| -------------------------------------------------------------- | --------------------- | --------------------- | ------------------------------------- | ------------------- | --------------------------------- |
| **Etapa 1: alumno 1, HU-01 y HU-02 hasta BDD-05d**             | Javier Sánchez Dólera | Diego Sánchez Cano    | Proyecto base compila                 | p4-etapa1-hu01-hu02 | En curso: HU-01 GREEN + UML HU-01 |
| **Etapa 2: alumno 2, HU-03 BDD-06–09, 10–12 y 13d**            | Diego Sánchez Cano    | Javier Sánchez Dólera | **Commit GREEN integrado de etapa 1** | [PR final]          | Pendiente de relevo               |
| **HU-03: límites 15/15, 12/18, 18/12, 11/19 y 19/11 en JUnit** | Diego Sánchez Cano    | Javier Sánchez Dólera | Dominio combinado                     | [tests/commits]     | Pendiente de relevo               |

**Commit obligatorio de relevo de la etapa 1:** [HASH y URL]. **Ejecución de regresión en ese commit:** [URL/reporte]. **UML de HU-02:** [URL]. La etapa 2 comienza después; no se exige alternancia continua ni implementación simultánea. Para grupos de una persona, la misma persona realiza ambas etapas.

**Incidencias de coordinación:** [bloqueo real, alternativa aplicada, revisión cruzada y resultado. Una frase por incidencia relevante].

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

| Regla                                                                               | HU    | Escenario BDD y feature                                                                                                                      | Datos representativos/límites                                                                     | Resultado observable acordado                                                             | Estado |
| ----------------------------------------------------------------------------------- | ----- | -------------------------------------------------------------------------------------------------------------------------------------------- | ------------------------------------------------------------------------------------------------- | ----------------------------------------------------------------------------------------- | ------ |
| RG-01: Propuesta dentro de la duración máxima de la sesión (`1 <= duracion <= max`) | HU-01 | `BDD-01a`, `BDD-01b`, `BDD-01c`, `BDD-01d` en [`hu01-register-proposal.feature`](src/test/resources/features/hu01-register-proposal.feature) | `DOJO-01` / `SES-001` (60 min): `PROP-001` (45), `PROP-004` (59), `PROP-005` (60), `PROP-006` (1) | Propuesta aceptada y recuperable con su duración, `dojoId` y `sessionId`                  | GREEN  |
| RG-02: Rechazo si la duración supera el máximo disponible de la sesión              | HU-01 | `BDD-02`, `BDD-02b` en [`hu01-register-proposal.feature`](src/test/resources/features/hu01-register-proposal.feature)                        | `PROP-002` (75 min) y `PROP-007` (61 min, límite +1)                                              | Rechazada con motivo `PROPOSAL_EXCEEDS_AVAILABLE_DURATION` y no registrada en repositorio | GREEN  |
| RG-03: Rechazo si la duración propuesta es nula (`<= 0`)                            | HU-01 | `BDD-03` en [`hu01-register-proposal.feature`](src/test/resources/features/hu01-register-proposal.feature)                                   | `PROP-003` (0 min)                                                                                | Rechazada con motivo `INVALID_PROPOSAL_DURATION` y no registrada en repositorio           | GREEN  |

**Acuerdos y dudas:**
- Hemos agrupado`BDD-01a–d` en un `Scenario Outline` (`Examples: valid durations`) y `BDD-02`/`BDD-02b` en otro (`Examples: exceeded durations`) porque comparten estructura de pasos y regla de negocio, variando únicamente el identificador y la duración.
- `BDD-03` se mantuvo como `Scenario` independiente para diferenciar explícitamente la regla de duración inválida (`INVALID_PROPOSAL_DURATION`) frente al exceso de duración.
- Asignamos un título distinto a cada tabla `Examples:` para evitar que Maven Surefire colisionara los nombres internos `Example #1.1` / `Example #1.2` entre los dos `Scenario Outline`

## 5. Auditoría del escenario intermedio de cada participante

**Alumno 1:** seleccionar un escenario significativo de HU-02. **Alumno 2:** seleccionar uno de HU-03, preferentemente BDD-13d, que exige introducir una nueva regla de dominio; ninguno presenta únicamente el laboratorio guiado ni una variante que ya pase sin desarrollo. Cada persona debe aportar commits y vídeo verificables de su etapa. Se evaluará con vídeo individual y commits auténticos.

### Participante A — Javier Sánchez Dólera

- **HU, escenario y regla:** [...]
- **Por qué es intermedio y significativo:** [regla nueva, colaboración o cambio de diseño].
- **Vídeo individual:** [URL externa, máximo 6–7 min].
- **Rama, PR y revisión:** [...]

| Hito | Commit/URL permanente | Test o archivo | Ejecución y resultado observable | Minuto del vídeo |
|---|---|---|---|---|
| ATDD-TEST: feature + Cucumber inicial | [...] | [...] | [pending / undefined / RED real; indicar cuál] | [...] |
| TDD-TEST: primer JUnit RED | [...] | [...] | [fallo de aserción / API todavía inexistente; no confundir con infraestructura] | [...] |
| TDD-FEAT: GREEN mínimo | [...] | [...] | [test y regresión; resultado] | [...] |
| TDD-TEST / TDD-FEAT: segundo microciclo, si existe | [...] | [...] | [...] | [...] |
| TDD-REFACTOR (si hubo) o decisión de no realizarla | [...] | [...] | [comportamiento conservado] | [...] |
| Pruebas de clase, contrato, colaboración | [...] | [...] | [regla protegida] | [...] |
| ATDD-FEAT: Cucumber final y regresión | [...] | [...] | [todos los Then reales + nº de pruebas] | [...] |
| CI final | [...] | [...] | [URL de Actions] | [...] |

**Qué hizo emerger el diseño:** [relacionar el test con la clase/interfaz/regla de dominio. Explicar un doble si aparece y sus límites].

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
| Tras HU-02 | [enlace]                                       |                                                                                          |                                                                                                                                                                                                                                                           |                                                                                                                                                                                                                                      |
| Tras HU-03 | [enlace]                                       |                                                                                          |                                                                                                                                                                                                                                                           |                                                                                                                                                                                                                                      |

**Cambio explicado en el vídeo:** [diagrama antes, diagrama después, hashes, responsabilidad trasladada, razón de la relación UML, pruebas de protección].

**Decisiones sobre herencia/composición:** [contrato de `Exercise` si existe, especializaciones y pruebas de sustitución; cuándo el combinado contiene componentes y por qué no implica necesariamente herencia].
## 7. Dobles de prueba y colaboración

| Dependencia                           | Puerto / límite                                 | Prueba y objetivo                                                                                                                                                                                   | Doble usado (stub / mock / fake)                                                                    | Qué garantiza / qué NO demuestra                                                                                                                                                           | Test/commit                                                                                                                                                                                                                                                                                                                                                                                                                       |
| ------------------------------------- | ----------------------------------------------- | --------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | --------------------------------------------------------------------------------------------------- | ------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------ | --------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| Persistencia de catálogo y propuestas | `DojoRepository` y `TrainingProposalRepository` | `RegisterProposalUseCaseTest` y `Hu01AcceptanceSuiteTest`: verificar aceptación, recuperación íntegra de campos (`id`, `dojoId`, `sessionId`, `durationMinutes`) y ausencia de guardado en rechazos | **Fake con estado** (`InMemoryDojoRepository` y `InMemoryTrainingProposalRepository` con `HashMap`) | Garantiza almacenamiento y recuperación real del estado y confirma que los rechazos no persisten datos. **No** demuestra persistencia en base de datos real, concurrencia ni transacciones | `RegisterProposalUseCaseTest` ([`551b9a1`](https://github.com/javiersanchezdolera777-blip/CalSo-JSD-DSC/commit/551b9a1), [`2a1ddde`](https://github.com/javiersanchezdolera777-blip/CalSo-JSD-DSC/commit/2a1ddde)) y `RegisterProposalSteps` ([`b730bd1`](https://github.com/javiersanchezdolera777-blip/CalSo-JSD-DSC/commit/b730bd1), [`43f5eae`](https://github.com/javiersanchezdolera777-blip/CalSo-JSD-DSC/commit/43f5eae)) |
| Proveedor IA                          | [pendiente HU-02/HU-03]                         |                                                                                                                                                                                                     |                                                                                                     | [...]                                                                                                                                                                                      | [...]                                                                                                                                                                                                                                                                                                                                                                                                                             |

**Aceptación integrada:** en HU-01, tanto `RegisterProposalUseCaseTest` como `Hu01AcceptanceSuiteTest` ejecutan el agregado real `Dojo`/`TrainingSession` a través de `RegisterProposalUseCase` junto a los repositorios fake en memoria. En `BDD-02`, `BDD-02b` y `BDD-03` se verifica explícitamente mediante `proposalRepository.findById(...).isEmpty()` que una propuesta rechazada **no se guarda**; en `BDD-01a–d` se recupera la entidad almacenada y se comprueban sus cuatro atributos en lugar de limitarnos a verificar una invocación a `save(...)`.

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

| Métrica / resultado | Valor real y alcance | Fuente, fecha, commit | Interpretación crítica / riesgo | Decisión / cambio y reevaluación |
|---|---|---|---|---|
| JUnit: ejecutados, errores, omitidos | [...] | [Surefire/Actions] | [...] | [...] |
| Cucumber: escenarios ejecutados, fallos y pending | [...] | [reporte/Actions] | [...] | [...] |
| JaCoCo líneas / ramas (código nuevo y total, si distinguible) | [...] | [reporte y alcance] | [...] | [...] |
| Quality Gate CalSo | [...] | [SonarQube URL/fecha] | [...] | [...] |
| Bugs / vulnerabilidades / smells significativos | [...] | [regla, clase, severidad] | [...] | [...] |
| Duplicación / complejidad / mantenibilidad | [...] | [informe y alcance] | [...] | [...] |
| Hallazgo analizado antes y después | [...] | [dos enlaces/resultados] | [...] | [...] |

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
