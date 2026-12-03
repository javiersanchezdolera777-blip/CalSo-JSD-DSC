package es.um.calso.dojoreservation.acceptance;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import es.um.calso.dojoreservation.application.usecase.RegisterProposalUseCase;
import es.um.calso.dojoreservation.application.usecase.RegistrationResult;
import es.um.calso.dojoreservation.domain.model.Dojo;
import es.um.calso.dojoreservation.domain.model.RejectionReason;
import es.um.calso.dojoreservation.domain.model.TrainingProposal;
import es.um.calso.dojoreservation.domain.port.DojoRepository;
import es.um.calso.dojoreservation.domain.port.TrainingProposalRepository;
import es.um.calso.dojoreservation.infrastructure.persistence.InMemoryDojoRepository;
import es.um.calso.dojoreservation.infrastructure.persistence.InMemoryTrainingProposalRepository;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import java.util.Optional;

public class RegisterProposalSteps {

    private final DojoRepository dojoRepository = new InMemoryDojoRepository();
    private final TrainingProposalRepository proposalRepository = new InMemoryTrainingProposalRepository();
    private final RegisterProposalUseCase useCase = new RegisterProposalUseCase(dojoRepository, proposalRepository);

    private String selectedDojoId;
    private RegistrationResult registrationResult;

    @Given("dojo {string} has the scheduled session {string}")
    public void dojoHasTheScheduledSession(String dojoId, String sessionId) {
        Dojo dojo = dojoRepository.findById(dojoId).orElseThrow();
        dojo.findSessionById(sessionId).orElseThrow();
        this.selectedDojoId = dojoId;
    }

    @When("the sensei registers proposal {string} of {int} minutes for session {string}")
    public void theSenseiRegistersProposalOfMinutesForSession(
            String proposalId, int durationMinutes, String sessionId) {
        this.registrationResult = useCase.register(selectedDojoId, sessionId, proposalId, durationMinutes);
    }

    @Then("the proposal is accepted")
    public void theProposalIsAccepted() {
        assertTrue(registrationResult.accepted());
    }

    @Then("proposal {string} can be retrieved with {int} minutes for dojo {string} and session {string}")
    public void proposalCanBeRetrievedWithMinutesForDojoAndSession(
            String proposalId, int durationMinutes, String dojoId, String sessionId) {
        Optional<TrainingProposal> stored = proposalRepository.findById(proposalId);
        assertTrue(stored.isPresent());
        assertEquals(proposalId, stored.get().id());
        assertEquals(durationMinutes, stored.get().durationMinutes());
        assertEquals(dojoId, stored.get().dojoId());
        assertEquals(sessionId, stored.get().sessionId());
    }

    @Then("the proposal is rejected with reason {string}")
    public void theProposalIsRejectedWithReason(String expectedReason) {
        assertFalse(registrationResult.accepted());
        assertEquals(
                Optional.of(RejectionReason.valueOf(expectedReason)),
                registrationResult.rejectionReason());
    }

    @Then("proposal {string} is not registered")
    public void proposalIsNotRegistered(String proposalId) {
        assertTrue(proposalRepository.findById(proposalId).isEmpty());
    }
}