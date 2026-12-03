package es.um.calso.dojoreservation.application.usecase;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertFalse;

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
}