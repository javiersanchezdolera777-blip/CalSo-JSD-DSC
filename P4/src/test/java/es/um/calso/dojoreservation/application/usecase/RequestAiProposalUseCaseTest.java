package es.um.calso.dojoreservation.application.usecase;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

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

import java.util.List;
import java.util.Set;
import java.util.concurrent.atomic.AtomicReference;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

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
}
