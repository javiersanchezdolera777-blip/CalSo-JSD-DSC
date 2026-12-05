package es.um.calso.dojoreservation.acceptance;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.verify;

import es.um.calso.dojoreservation.application.usecase.RegisterProposalUseCase;
import es.um.calso.dojoreservation.application.usecase.RegistrationResult;
import es.um.calso.dojoreservation.domain.model.Dojo;
import es.um.calso.dojoreservation.domain.model.Exercise;
import es.um.calso.dojoreservation.domain.model.ExerciseIntensity;
import es.um.calso.dojoreservation.domain.model.PhysicalExercise;
import es.um.calso.dojoreservation.domain.model.RejectionReason;
import es.um.calso.dojoreservation.domain.model.TechnicalExercise;
import es.um.calso.dojoreservation.domain.model.TrainingProposal;
import es.um.calso.dojoreservation.domain.model.Weapon;
import es.um.calso.dojoreservation.domain.port.DojoRepository;
import es.um.calso.dojoreservation.domain.port.TrainingProposalRepository;
import es.um.calso.dojoreservation.infrastructure.persistence.InMemoryDojoRepository;
import es.um.calso.dojoreservation.infrastructure.persistence.InMemoryTrainingProposalRepository;
import io.cucumber.datatable.DataTable;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import es.um.calso.dojoreservation.application.usecase.RequestAiProposalUseCase;

public class RegisterProposalSteps {

    private final DojoRepository dojoRepository = new InMemoryDojoRepository();
    private final TrainingProposalRepository proposalRepository =
            spy(new InMemoryTrainingProposalRepository());
    private final RegisterProposalUseCase useCase = new RegisterProposalUseCase(dojoRepository, proposalRepository);
    
    private String aiProviderResponse;
    private final RequestAiProposalUseCase aiProposalUseCase =new RequestAiProposalUseCase(dojoRepository, proposalRepository,(dojo, session) -> aiProviderResponse);

    private String selectedDojoId;
    private RegistrationResult registrationResult;
    private List<Exercise> submittedExercises;

    @Given("dojo {string} has the scheduled session {string}")
    public void dojoHasTheScheduledSession(String dojoId, String sessionId) {
        Dojo dojo = dojoRepository.findById(dojoId).orElseThrow();
        dojo.findSessionById(sessionId).orElseThrow();
        this.selectedDojoId = dojoId;
    }
    @Given("the AI provider returns the following JSON:")
    public void theAiProviderReturnsTheFollowingJson(String json) {
        this.aiProviderResponse = json;
    }

    @When("the sensei registers proposal {string} of {int} minutes for session {string}")
    public void theSenseiRegistersProposalOfMinutesForSession(
            String proposalId, int durationMinutes, String sessionId) {
        this.submittedExercises = List.of();
        this.registrationResult = useCase.register(selectedDojoId, sessionId, proposalId, durationMinutes);
    }

    @When("the sensei registers detailed proposal {string} of {int} minutes for session {string} with exercises:")
    public void theSenseiRegistersDetailedProposalWithExercises(
            String proposalId, int durationMinutes, String sessionId, DataTable exercisesTable) {
        List<Exercise> exercises = exercisesTable.asMaps(String.class, String.class).stream()
                .map(this::toExercise)
                .toList();
        this.submittedExercises = exercises;
        this.registrationResult =
                useCase.register(selectedDojoId, sessionId, proposalId, durationMinutes, exercises);
    }
    
    @When("the sensei registers detailed proposal {string} of {int} minutes for session {string} with an empty list of exercises")
    public void theSenseiRegistersDetailedProposalWithEmptyExercises(
            String proposalId, int durationMinutes, String sessionId) {
        this.submittedExercises = List.of();
        this.registrationResult =
                useCase.register(selectedDojoId, sessionId, proposalId, durationMinutes, List.of());
    }
    
    @When("the sensei requests an AI proposal for session {string}")
    public void theSenseiRequestsAnAiProposalForSession(String sessionId) {
        this.submittedExercises = null;
        this.registrationResult =
                aiProposalUseCase.request(selectedDojoId, sessionId);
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

    @Then("proposal {string} can be retrieved with {int} minutes, {int} exercises, for dojo {string} and session {string}")
    public void proposalCanBeRetrievedWithExercisesForDojoAndSession(
            String proposalId, int durationMinutes, int expectedExercises, String dojoId, String sessionId) {
        Optional<TrainingProposal> stored = proposalRepository.findById(proposalId);
        assertTrue(stored.isPresent());
        assertEquals(proposalId, stored.get().id());
        assertEquals(durationMinutes, stored.get().durationMinutes());
        assertEquals(dojoId, stored.get().dojoId());
        assertEquals(sessionId, stored.get().sessionId());
        assertEquals(expectedExercises, stored.get().exercises().size());
        if (submittedExercises != null) {
            assertEquals(submittedExercises, stored.get().exercises());
        }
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
    @Then("no proposal is registered for session {string}")
    public void noProposalIsRegisteredForSession(String sessionId) {
        verify(proposalRepository, never()).save(
                argThat(proposal -> proposal != null
                        && sessionId.equals(proposal.sessionId())));
    }

    private Exercise toExercise(Map<String, String> row) {
        String type = row.get("type").trim();
        int duration = Integer.parseInt(row.get("duration").trim());
        return switch (type) {
            case "TECHNICAL" -> new TechnicalExercise(duration, parseWeapons(row.get("weapons")));
            case "PHYSICAL" -> new PhysicalExercise(
                    duration, ExerciseIntensity.valueOf(row.get("intensity").trim()));
            default -> throw new IllegalArgumentException("Unsupported exercise type: " + type);
        };
    }

    private Set<Weapon> parseWeapons(String weaponsCell) {
        if (weaponsCell == null || weaponsCell.isBlank()) {
            return Set.of();
        }
        return Arrays.stream(weaponsCell.split(","))
                .map(String::trim)
                .filter(name -> !name.isEmpty())
                .map(Weapon::new)
                .collect(Collectors.toSet());
    }
}