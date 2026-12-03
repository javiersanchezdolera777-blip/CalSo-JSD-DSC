package es.um.calso.dojoreservation.application.usecase;

import static org.junit.jupiter.api.Assertions.assertTrue;

import es.um.calso.dojoreservation.domain.port.DojoRepository;
import es.um.calso.dojoreservation.infrastructure.persistence.InMemoryDojoRepository;
import org.junit.jupiter.api.Test;

class RegisterProposalUseCaseTest {

    @Test
    void testGivenScheduledSessionOf60MinutesWhenRegister45MinuteProposalThenAccepted() {
        DojoRepository dojoRepository = new InMemoryDojoRepository();
        RegisterProposalUseCase useCase = new RegisterProposalUseCase(dojoRepository);

        boolean accepted = useCase.register("DOJO-01", "SES-001", "PROP-001", 45);

        assertTrue(accepted);
    }
}