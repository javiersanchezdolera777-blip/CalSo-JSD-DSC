package es.um.calso.dojoreservation.application.usecase;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import es.um.calso.dojoreservation.domain.model.RejectionReason;
import es.um.calso.dojoreservation.domain.model.TrainingProposal;
import es.um.calso.dojoreservation.domain.port.DojoRepository;
import es.um.calso.dojoreservation.domain.port.TrainingProposalRepository;
import es.um.calso.dojoreservation.infrastructure.persistence.InMemoryDojoRepository;
import es.um.calso.dojoreservation.infrastructure.persistence.InMemoryTrainingProposalRepository;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class RegisterProposalUseCaseTest {

    @Test
    void testGivenScheduledSessionOf60MinutesWhenRegister45MinuteProposalThenAccepted() {
        DojoRepository dojoRepository = new InMemoryDojoRepository();
        TrainingProposalRepository proposalRepository = new InMemoryTrainingProposalRepository();
        RegisterProposalUseCase useCase = new RegisterProposalUseCase(dojoRepository, proposalRepository);

        boolean accepted = useCase.register("DOJO-01", "SES-001", "PROP-001", 45);

        assertTrue(accepted);
    }

    @Test
    void testGivenValidProposalWhenRegisterThenProposalCanBeRetrievedWithDojoAndSession() {
        DojoRepository dojoRepository = new InMemoryDojoRepository();
        TrainingProposalRepository proposalRepository = new InMemoryTrainingProposalRepository();
        RegisterProposalUseCase useCase = new RegisterProposalUseCase(dojoRepository, proposalRepository);

        useCase.register("DOJO-01", "SES-001", "PROP-001", 45);

        Optional<TrainingProposal> stored = proposalRepository.findById("PROP-001");
        assertTrue(stored.isPresent());
        assertEquals("PROP-001", stored.get().id());
        assertEquals("DOJO-01", stored.get().dojoId());
        assertEquals("SES-001", stored.get().sessionId());
        assertEquals(45, stored.get().durationMinutes());
    }

    @Test
    void testGivenZeroDurationProposalWhenRegisterThenRejectedAndNotStored() {
        DojoRepository dojoRepository = new InMemoryDojoRepository();
        TrainingProposalRepository proposalRepository = new InMemoryTrainingProposalRepository();
        RegisterProposalUseCase useCase = new RegisterProposalUseCase(dojoRepository, proposalRepository);

        boolean accepted = useCase.register("DOJO-01", "SES-001", "PROP-003", 0);

        assertFalse(accepted);
        assertTrue(proposalRepository.findById("PROP-003").isEmpty());
    }

    @Test
    void testGivenProposalExceedingAvailableDurationWhenRegisterWithOutcomeThenRejectedWithExceedsReason() {
        DojoRepository dojoRepository = new InMemoryDojoRepository();
        TrainingProposalRepository proposalRepository = new InMemoryTrainingProposalRepository();
        RegisterProposalUseCase useCase = new RegisterProposalUseCase(dojoRepository, proposalRepository);

        RegistrationResult result = useCase.registerWithOutcome("DOJO-01", "SES-001", "PROP-002", 75);

        assertFalse(result.accepted());
        assertEquals(Optional.of(RejectionReason.PROPOSAL_EXCEEDS_AVAILABLE_DURATION), result.rejectionReason());
        assertTrue(proposalRepository.findById("PROP-002").isEmpty());
    }

    @Test
    void testGivenProposalOneMinuteAboveLimitWhenRegisterWithOutcomeThenRejectedWithExceedsReason() {
        DojoRepository dojoRepository = new InMemoryDojoRepository();
        TrainingProposalRepository proposalRepository = new InMemoryTrainingProposalRepository();
        RegisterProposalUseCase useCase = new RegisterProposalUseCase(dojoRepository, proposalRepository);

        RegistrationResult result = useCase.registerWithOutcome("DOJO-01", "SES-001", "PROP-007", 61);

        assertFalse(result.accepted());
        assertEquals(Optional.of(RejectionReason.PROPOSAL_EXCEEDS_AVAILABLE_DURATION), result.rejectionReason());
        assertTrue(proposalRepository.findById("PROP-007").isEmpty());
    }

    @Test
    void testGivenZeroDurationProposalWhenRegisterWithOutcomeThenRejectedWithInvalidDurationReason() {
        DojoRepository dojoRepository = new InMemoryDojoRepository();
        TrainingProposalRepository proposalRepository = new InMemoryTrainingProposalRepository();
        RegisterProposalUseCase useCase = new RegisterProposalUseCase(dojoRepository, proposalRepository);

        RegistrationResult result = useCase.registerWithOutcome("DOJO-01", "SES-001", "PROP-003", 0);

        assertFalse(result.accepted());
        assertEquals(Optional.of(RejectionReason.INVALID_PROPOSAL_DURATION), result.rejectionReason());
        assertTrue(proposalRepository.findById("PROP-003").isEmpty());
    }
}