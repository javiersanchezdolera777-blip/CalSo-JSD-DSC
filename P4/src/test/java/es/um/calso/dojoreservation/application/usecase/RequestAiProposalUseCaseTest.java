package es.um.calso.dojoreservation.application.usecase;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.fail;
import es.um.calso.dojoreservation.domain.model.Dojo;
import es.um.calso.dojoreservation.domain.model.Exercise;
import es.um.calso.dojoreservation.domain.model.ExerciseIntensity;
import es.um.calso.dojoreservation.domain.model.PhysicalExercise;
import es.um.calso.dojoreservation.domain.model.TechnicalExercise;
import es.um.calso.dojoreservation.domain.model.TrainingProposal;
import es.um.calso.dojoreservation.domain.model.TrainingSession;
import es.um.calso.dojoreservation.domain.model.TrainingLevel;
import es.um.calso.dojoreservation.domain.model.Weapon;
import es.um.calso.dojoreservation.domain.port.DojoRepository;
import es.um.calso.dojoreservation.domain.port.AiProposalProvider;
import es.um.calso.dojoreservation.domain.port.TrainingProposalRepository;
import es.um.calso.dojoreservation.infrastructure.persistence.InMemoryDojoRepository;
import es.um.calso.dojoreservation.infrastructure.persistence.InMemoryTrainingProposalRepository;
import es.um.calso.dojoreservation.domain.port.TrainingProposalRepository;
import es.um.calso.dojoreservation.domain.model.TrainingProposal;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;

import es.um.calso.dojoreservation.domain.model.CombinedExercise;

import java.util.List;
import java.util.Set;
import java.util.concurrent.atomic.AtomicReference;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;


class RequestAiProposalUseCaseTest {

    private DojoRepository dojoRepository;
    private TrainingProposalRepository proposalRepository;
    private RequestAiProposalUseCase useCase;

    private AtomicReference<Dojo> requestedDojo;
    private AtomicReference<TrainingSession> requestedSession;

    private static final String VALID_AI_RESPONSE = """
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
        """;

	private String combinedJson(
	        String proposalId,
	        int proposalDuration,
	        int combinedDuration,
	        int technicalDuration,
	        int physicalDuration) {
	
	    return """
	        {
	          "proposalId": "%s",
	          "durationMinutes": %d,
	          "exercises": [{
	            "type": "COMBINED",
	            "description": "Basic mixed training",
	            "durationMinutes": %d,
	            "technical": {
	              "description": "BO basics",
	              "durationMinutes": %d,
	              "requiredWeapons": ["BO"]
	            },
	            "physical": {
	              "description": "Mobility",
	              "durationMinutes": %d,
	              "intensity": "LOW"
	            }
	          }]
	        }
	        """.formatted(
	                proposalId,
	                proposalDuration,
	                combinedDuration,
	                technicalDuration,
	                physicalDuration);
	}
	
	private void assertAcceptedCombinedProposal(
	        String proposalId,
	        int technicalMinutes,
	        int physicalMinutes) {
	
	    String response = combinedJson(
	            proposalId, 30, 30, technicalMinutes, physicalMinutes);
	
	    AiProposalProvider provider = (dojo, session) -> response;
	
	    RequestAiProposalUseCase combinedUseCase =
	            new RequestAiProposalUseCase(
	                    dojoRepository,
	                    proposalRepository,
	                    provider);
	
	    RegistrationResult result =
	            combinedUseCase.request("DOJO-01", "SES-001");
	
	    assertTrue(result.accepted());
	
	    TrainingProposal proposal = proposalRepository
	            .findById(proposalId)
	            .orElseThrow();
	
	    assertEquals("DOJO-01", proposal.dojoId());
	    assertEquals("SES-001", proposal.sessionId());
	    assertEquals(30, proposal.durationMinutes());
	    assertEquals(1, proposal.exercises().size());
	
	    Exercise exercise = proposal.exercises().get(0);
	
	    assertTrue(exercise instanceof CombinedExercise);
	
	    CombinedExercise combined = (CombinedExercise) exercise;
	
	    assertEquals(technicalMinutes,
	            combined.technicalExercise().durationMinutes());
	
	    assertEquals(physicalMinutes,
	            combined.physicalExercise().durationMinutes());
	}

	private RegistrationResult requestCombinedProposal(
	        String proposalId,
	        int proposalDuration,
	        int combinedDuration,
	        int technicalDuration,
	        int physicalDuration,
	        TrainingProposalRepository repository) {
	
	    String response = combinedJson(
	            proposalId,
	            proposalDuration,
	            combinedDuration,
	            technicalDuration,
	            physicalDuration);
	
	    AiProposalProvider provider = (dojo, session) -> response;
	
	    RequestAiProposalUseCase combinedUseCase =
	            new RequestAiProposalUseCase(
	                    dojoRepository,
	                    repository,
	                    provider);
	
	    return combinedUseCase.request("DOJO-01", "SES-001");
}




    @BeforeEach
    void setUp() {
        dojoRepository = new InMemoryDojoRepository();
        proposalRepository = new InMemoryTrainingProposalRepository();

        requestedDojo = new AtomicReference<>();
        requestedSession = new AtomicReference<>();

        // Stub: devuelve siempre una respuesta JSON controlada.
        AiProposalProvider provider = (dojo, session) -> {
            requestedDojo.set(dojo);
            requestedSession.set(session);
            return VALID_AI_RESPONSE;
        };

        useCase = new RequestAiProposalUseCase(
                dojoRepository,
                proposalRepository,
                provider);
    }

    @Test
    void testGivenValidAiResponseWhenRequestForSelectedSessionThenProposalIsAcceptedAndStored() {

        // When: solicitamos una propuesta IA para la sesión seleccionada.
        RegistrationResult result = useCase.request("DOJO-01", "SES-001");

        // Then: la propuesta debe aceptarse.
        assertTrue(result.accepted());
        assertTrue(result.rejectionReason().isEmpty());

        // Then: el proveedor debe recibir el dojo y la sesión seleccionados.
        assertEquals("DOJO-01", requestedDojo.get().id());
        assertEquals("SES-001", requestedSession.get().id());
        assertEquals(60, requestedSession.get().maximumDurationMinutes());
        assertEquals(TrainingLevel.BEGINNER, requestedSession.get().level());

        // Then: la propuesta debe recuperarse del repositorio.
        TrainingProposal proposal = proposalRepository
                .findById("PROP-IA-001")
                .orElseThrow();

        assertEquals("PROP-IA-001", proposal.id());
        assertEquals("DOJO-01", proposal.dojoId());
        assertEquals("SES-001", proposal.sessionId());
        assertEquals(45, proposal.durationMinutes());
        assertEquals(2, proposal.exercises().size());

        // Then: el primer ejercicio debe conservar sus datos técnicos.
        Exercise first = proposal.exercises().get(0);
        assertTrue(first instanceof TechnicalExercise);

        TechnicalExercise technical = (TechnicalExercise) first;

        assertEquals(25, technical.durationMinutes());
        assertEquals(Set.of(new Weapon("BO")), technical.requiredWeapons());

        // Then: el segundo ejercicio debe conservar sus datos físicos.
        Exercise second = proposal.exercises().get(1);
        assertTrue(second instanceof PhysicalExercise);

        PhysicalExercise physical = (PhysicalExercise) second;

        assertEquals(20, physical.durationMinutes());
        assertEquals(ExerciseIntensity.LOW, physical.intensity());
    }
	
	@Test
	void testGivenMalformedAiJsonWhenRequestThenRejectedAsExternalResponseInvalidAndNotStored() {
	    String malformedResponse = """
	        {
	          "proposalId": "PROP-IA-010",
	          "durationMinutes" : 30,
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
	              "description":  "Mobility",
	              "durationMinutes": 15,
	              "intensity": "LOW"
	            }
	          }
	        }
	        """;
	
	    AiProposalProvider malformedProvider =
	            (dojo, session) -> malformedResponse;
	
	    RequestAiProposalUseCase malformedUseCase =
	            new RequestAiProposalUseCase(
	                    dojoRepository,
	                    proposalRepository,
	                    malformedProvider);
	
	    RegistrationResult result;
	
	    try {
	        result = malformedUseCase.request("DOJO-01", "SES-001");
	    } catch (IllegalArgumentException exception) {
	
	        assertTrue(
	                proposalRepository.findById("PROP-IA-010").isEmpty());
	
	        fail("El JSON malformado debe producir EXTERNAL_RESPONSE_INVALID "
	                + "en lugar de lanzar una excepción");
	        return;
	    }
	
	    assertFalse(result.accepted());
	
	    assertEquals(
	            "EXTERNAL_RESPONSE_INVALID",
	            result.rejectionReason().orElseThrow().name());
	
	    assertTrue(
	            proposalRepository.findById("PROP-IA-010").isEmpty());
	}


	@Test
	void testGivenAiProviderReturnsAccessErrorWhenRequestThenServiceUnavailableAndNotStored() {
	
	    // Mock: permite comprobar que nunca se guarda una propuesta.
	    TrainingProposalRepository repositoryMock =
	            mock(TrainingProposalRepository.class);
	
	    // Stub: devuelve la respuesta de error acordada.
	    AiProposalProvider unavailableProvider =
	            (dojo, session) -> "{\"error\": \"Invalid access\"}";
	
	    RequestAiProposalUseCase errorUseCase =
	            new RequestAiProposalUseCase(
	                    dojoRepository,
	                    repositoryMock,
	                    unavailableProvider);
	
	    RegistrationResult result =
	            errorUseCase.request("DOJO-01", "SES-001");
	
	    assertFalse(result.accepted());
	
	    assertEquals(
	            "AI_SERVICE_UNAVAILABLE",
	            result.rejectionReason().orElseThrow().name());
	
	    // El proveedor no disponible nunca debe provocar un guardado.
	    verify(repositoryMock, never()).save(any(TrainingProposal.class));
	}

	@Test
	void testGivenValidCombinedAiResponseWhenRequestThenProposalIsAcceptedAndStored() {
	
	    String combinedResponse = """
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
	        """;
	
	    AiProposalProvider combinedProvider =
	            (dojo, session) -> combinedResponse;
	
	    RequestAiProposalUseCase combinedUseCase =
	            new RequestAiProposalUseCase(
	                    dojoRepository,
	                    proposalRepository,
	                    combinedProvider);
	
	    RegistrationResult result = assertDoesNotThrow(
	            () -> combinedUseCase.request("DOJO-01", "SES-001"));
	
	    assertTrue(result.accepted());
	
	    TrainingProposal proposal = proposalRepository
	            .findById("PROP-IA-010")
	            .orElseThrow();
	
	    assertEquals("DOJO-01", proposal.dojoId());
	    assertEquals("SES-001", proposal.sessionId());
	    assertEquals(30, proposal.durationMinutes());
	    assertEquals(1, proposal.exercises().size());
	
	    Exercise exercise = proposal.exercises().get(0);
	
	    assertTrue(exercise instanceof CombinedExercise);
	
	    CombinedExercise combined = (CombinedExercise) exercise;
	
	    assertEquals(30, combined.durationMinutes());
	
	    assertEquals(
	            15,
	            combined.technicalExercise().durationMinutes());
	
	    assertEquals(
	            Set.of(new Weapon("BO")),
	            combined.technicalExercise().requiredWeapons());
	
	    assertEquals(
	            15,
	            combined.physicalExercise().durationMinutes());
	
	    assertEquals(
	            ExerciseIntensity.LOW,
	            combined.physicalExercise().intensity());
	}

	@Test
	void testGivenUnbalancedCombinedAiResponseWhenRequestThenRejectedAndNotStored() {
	
	    String unbalancedResponse = """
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
	        """;
	
	    AiProposalProvider unbalancedProvider =
	            (dojo, session) -> unbalancedResponse;
	
	    TrainingProposalRepository repositoryMock =
	            mock(TrainingProposalRepository.class);
	
	    RequestAiProposalUseCase unbalancedUseCase =
	            new RequestAiProposalUseCase(
	                    dojoRepository,
	                    repositoryMock,
	                    unbalancedProvider);
	
	    RegistrationResult result;
	
	    try {
	        result = unbalancedUseCase.request("DOJO-01", "SES-001");
	    } catch (IllegalArgumentException exception) {
	        fail("An unbalanced combined exercise must return "
	                + "COMBINED_EXERCISE_UNBALANCED instead of throwing an exception");
	        return;
	    }
	
	    assertFalse(result.accepted());
	
	    assertEquals(
	            "COMBINED_EXERCISE_UNBALANCED",
	            result.rejectionReason().orElseThrow().name());
	
	    verify(repositoryMock, never()).save(any(TrainingProposal.class));
	}
	
	@Test
	void testGivenCombinedExerciseWith12And18MinutesWhenRequestThenAcceptedAndRetrieved() {
	    assertAcceptedCombinedProposal("PROP-IA-012", 12, 18);
	}

	@Test
	void testGivenCombinedExerciseWith18And12MinutesWhenRequestThenAcceptedAndRetrieved() {
	    assertAcceptedCombinedProposal("PROP-IA-018", 18, 12);
	}

	@Test
	void testGivenUnbalancedCombined19And11WhenRequestThenRejectedAndNotStored() {
	
	    String response = combinedJson(
	            "PROP-IA-019", 30, 30, 19, 11);
	
	    TrainingProposalRepository repositoryMock =
	            mock(TrainingProposalRepository.class);
	
	    AiProposalProvider provider = (dojo, session) -> response;
	
	    RequestAiProposalUseCase combinedUseCase =
	            new RequestAiProposalUseCase(
	                    dojoRepository,
	                    repositoryMock,
	                    provider);
	
	    RegistrationResult result =
	            combinedUseCase.request("DOJO-01", "SES-001");
	
	    assertFalse(result.accepted());
	
	    assertEquals(
	            "COMBINED_EXERCISE_UNBALANCED",
	            result.rejectionReason().orElseThrow().name());
	
	    verify(repositoryMock, never()).save(any(TrainingProposal.class));
	}

	@Test
	void testGivenUnbalancedCombinedExceedingSessionDurationWhenRequestThenGlobalDurationRejectionHasPriority() {
	
	    TrainingProposalRepository repositoryMock =
	            mock(TrainingProposalRepository.class);
	
	    RegistrationResult result = requestCombinedProposal(
	            "PROP-PRIORITY-075",
	            75, 75, 27, 48,
	            repositoryMock);
	
	    assertFalse(result.accepted());
	
	    assertEquals(
	            "PROPOSAL_EXCEEDS_AVAILABLE_DURATION",
	            result.rejectionReason().orElseThrow().name());
	
	    verify(repositoryMock, never()).save(any(TrainingProposal.class));
	}
	
	@Test
	void testGivenUnbalancedCombinedWithIncorrectProposalSumWhenRequestThenStructuralRejectionHasPriority() {
	
	    TrainingProposalRepository repositoryMock =
	            mock(TrainingProposalRepository.class);
	
	    RegistrationResult result = requestCombinedProposal(
	            "PROP-PRIORITY-031",
	            31, 30, 11, 19,
	            repositoryMock);
	
	    assertFalse(result.accepted());
	
	    assertEquals(
	            "EXERCISE_DURATION_MISMATCH",
	            result.rejectionReason().orElseThrow().name());
	
	    verify(repositoryMock, never()).save(any(TrainingProposal.class));
	}
	
	@Test
	void testGivenCombinedWithNonPositiveComponentDurationWhenRequestThenInvalidExerciseDuration() {
	
	    TrainingProposalRepository repositoryMock =
	            mock(TrainingProposalRepository.class);
	
	    RegistrationResult result;
	
	    try {
	        result = requestCombinedProposal(
	                "PROP-INVALID-DURATION",
	                30, 30, 0, 30,
	                repositoryMock);
	    } catch (IllegalArgumentException exception) {
	        fail("A non-positive component duration must return "
	                + "INVALID_EXERCISE_DURATION instead of throwing an exception");
	        return;
	    }
	
	    assertFalse(result.accepted());
	
	    assertEquals(
	            "INVALID_EXERCISE_DURATION",
	            result.rejectionReason().orElseThrow().name());
	
	    verify(repositoryMock, never()).save(any(TrainingProposal.class));
	}


}
