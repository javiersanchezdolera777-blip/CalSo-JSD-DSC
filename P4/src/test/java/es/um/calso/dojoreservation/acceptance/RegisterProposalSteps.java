package es.um.calso.dojoreservation.acceptance;

import es.um.calso.dojoreservation.domain.model.Dojo;
import es.um.calso.dojoreservation.domain.port.DojoRepository;
import es.um.calso.dojoreservation.infrastructure.persistence.InMemoryDojoRepository;
import io.cucumber.java.PendingException;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

public class RegisterProposalSteps {

    private final DojoRepository dojoRepository = new InMemoryDojoRepository();
    private String selectedDojoId;

    @Given("dojo {string} has the scheduled session {string}")
    public void dojoHasTheScheduledSession(String dojoId, String sessionId) {
        Dojo dojo = dojoRepository.findById(dojoId).orElseThrow();
        dojo.findSessionById(sessionId).orElseThrow();
        this.selectedDojoId = dojoId;
    }

    @When("the sensei registers proposal {string} of {int} minutes for session {string}")
    public void theSenseiRegistersProposalOfMinutesForSession(
            String proposalId, int durationMinutes, String sessionId) {
        throw new PendingException();
    }

    @Then("the proposal is accepted")
    public void theProposalIsAccepted() {
        throw new PendingException();
    }

    @Then("proposal {string} can be retrieved with {int} minutes for dojo {string} and session {string}")
    public void proposalCanBeRetrievedWithMinutesForDojoAndSession(
            String proposalId, int durationMinutes, String dojoId, String sessionId) {
        throw new PendingException();
    }
}