package es.um.calso.dojoreservation.application.usecase;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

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
import java.util.List;
import java.util.Optional;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class RegisterProposalUseCaseTest {

    private TrainingProposalRepository proposalRepository;
    private RegisterProposalUseCase useCase;

    @BeforeEach
    void setUp() {
        DojoRepository dojoRepository = new InMemoryDojoRepository();
        this.proposalRepository = new InMemoryTrainingProposalRepository();
        this.useCase = new RegisterProposalUseCase(dojoRepository, proposalRepository);
    }

    @Test
    void testGivenScheduledSessionOf60MinutesWhenRegister45MinuteProposalThenAccepted() {
        RegistrationResult result = useCase.register("DOJO-01", "SES-001", "PROP-001", 45);

        assertTrue(result.accepted());
        assertTrue(result.rejectionReason().isEmpty());
    }

    @Test
    void testGivenValidProposalWhenRegisterThenProposalCanBeRetrievedWithDojoAndSession() {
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
        RegistrationResult result = useCase.register("DOJO-01", "SES-001", "PROP-003", 0);

        assertFalse(result.accepted());
        assertTrue(proposalRepository.findById("PROP-003").isEmpty());
    }

    @Test
    void testGivenProposalExceedingAvailableDurationWhenRegisterThenRejectedWithExceedsReason() {
        RegistrationResult result = useCase.register("DOJO-01", "SES-001", "PROP-002", 75);

        assertFalse(result.accepted());
        assertEquals(Optional.of(RejectionReason.PROPOSAL_EXCEEDS_AVAILABLE_DURATION), result.rejectionReason());
        assertTrue(proposalRepository.findById("PROP-002").isEmpty());
    }

    @Test
    void testGivenProposalOneMinuteAboveLimitWhenRegisterThenRejectedWithExceedsReason() {
        RegistrationResult result = useCase.register("DOJO-01", "SES-001", "PROP-007", 61);

        assertFalse(result.accepted());
        assertEquals(Optional.of(RejectionReason.PROPOSAL_EXCEEDS_AVAILABLE_DURATION), result.rejectionReason());
        assertTrue(proposalRepository.findById("PROP-007").isEmpty());
    }

    @Test
    void testGivenZeroDurationProposalWhenRegisterThenRejectedWithInvalidDurationReason() {
        RegistrationResult result = useCase.register("DOJO-01", "SES-001", "PROP-003", 0);

        assertFalse(result.accepted());
        assertEquals(Optional.of(RejectionReason.INVALID_PROPOSAL_DURATION), result.rejectionReason());
        assertTrue(proposalRepository.findById("PROP-003").isEmpty());
    }

    @Test
    void testGivenValidMixedProposalWhenRegisterThenAcceptedAndRetrievableWithExercises() {
        List<Exercise> exercises = List.of(
                new TechnicalExercise(25, Set.of(new Weapon("BO"))),
                new PhysicalExercise(20, ExerciseIntensity.LOW));

        RegistrationResult result = useCase.register("DOJO-01", "SES-001", "PROP-MIX-005A", 45, exercises);

        assertTrue(result.accepted());
        assertTrue(result.rejectionReason().isEmpty());
        Optional<TrainingProposal> stored = proposalRepository.findById("PROP-MIX-005A");
        assertTrue(stored.isPresent());
        assertEquals("PROP-MIX-005A", stored.get().id());
        assertEquals("DOJO-01", stored.get().dojoId());
        assertEquals("SES-001", stored.get().sessionId());
        assertEquals(45, stored.get().durationMinutes());
        assertEquals(exercises, stored.get().exercises());
    }
    
    @Test
    void testGivenDetailedProposalWithEmptyExercisesWhenRegisterThenRejectedWithExercisesRequired() {
        RegistrationResult result = useCase.register("DOJO-01", "SES-001", "PROP-MIX-005C", 45, List.of());

        assertFalse(result.accepted());
        assertEquals(Optional.of(RejectionReason.EXERCISES_REQUIRED), result.rejectionReason());
        assertTrue(proposalRepository.findById("PROP-MIX-005C").isEmpty());
    }
    
    @Test
    void testGivenExerciseWithZeroDurationWhenRegisterThenRejectedWithInvalidExerciseDuration() {
        List<Exercise> exercises = List.of(
                new TechnicalExercise(0, Set.of(new Weapon("BO"))),
                new PhysicalExercise(45, ExerciseIntensity.LOW));

        RegistrationResult result = useCase.register("DOJO-01", "SES-001", "PROP-MIX-005D", 45, exercises);

        assertFalse(result.accepted());
        assertEquals(Optional.of(RejectionReason.INVALID_EXERCISE_DURATION), result.rejectionReason());
        assertTrue(proposalRepository.findById("PROP-MIX-005D").isEmpty());
    }

    @Test
    void testGivenExerciseWithNegativeDurationWhenRegisterThenRejectedWithInvalidExerciseDuration() {
        List<Exercise> exercises = List.of(
                new TechnicalExercise(-5, Set.of(new Weapon("BO"))),
                new PhysicalExercise(50, ExerciseIntensity.LOW));

        RegistrationResult result = useCase.register("DOJO-01", "SES-001", "PROP-MIX-005D-NEG", 45, exercises);

        assertFalse(result.accepted());
        assertEquals(Optional.of(RejectionReason.INVALID_EXERCISE_DURATION), result.rejectionReason());
        assertTrue(proposalRepository.findById("PROP-MIX-005D-NEG").isEmpty());
    }
    
    @Test
    void testGivenExercisesDurationSumMismatchWhenRegisterThenRejectedWithDurationMismatch() {
        List<Exercise> exercises = List.of(
                new TechnicalExercise(25, Set.of(new Weapon("BO"))),
                new PhysicalExercise(20, ExerciseIntensity.LOW));

        RegistrationResult result = useCase.register("DOJO-01", "SES-001", "PROP-MIX-005B", 50, exercises);

        assertFalse(result.accepted());
        assertEquals(Optional.of(RejectionReason.EXERCISE_DURATION_MISMATCH), result.rejectionReason());
        assertTrue(proposalRepository.findById("PROP-MIX-005B").isEmpty());
    }
    
    @Test
    void testGivenTechnicalExerciseWithUnavailableWeaponWhenRegisterThenRejectedWithWeaponUnavailable() {
        List<Exercise> exercises = List.of(
                new TechnicalExercise(45, Set.of(new Weapon("NUNCHAKU"))));

        RegistrationResult result = useCase.register("DOJO-01", "SES-001", "PROP-TEC-004", 45, exercises);

        assertFalse(result.accepted());
        assertEquals(Optional.of(RejectionReason.REQUIRED_WEAPON_UNAVAILABLE), result.rejectionReason());
        assertTrue(proposalRepository.findById("PROP-TEC-004").isEmpty());
    }
    
    @Test
    void testGivenPhysicalExerciseWithDisallowedIntensityForBeginnerWhenRegisterThenRejected() {
        List<Exercise> exercises = List.of(
                new PhysicalExercise(45, ExerciseIntensity.HIGH));

        RegistrationResult result = useCase.register("DOJO-01", "SES-001", "PROP-FIS-005", 45, exercises);

        assertFalse(result.accepted());
        assertEquals(Optional.of(RejectionReason.INTENSITY_NOT_ALLOWED), result.rejectionReason());
        assertTrue(proposalRepository.findById("PROP-FIS-005").isEmpty());
    }
    
    @Test
    void testGivenUnavailableWeaponAndDisallowedIntensityWhenRegisterThenIntensityTakesPriority() {
        List<Exercise> exercises = List.of(
                new TechnicalExercise(25, Set.of(new Weapon("NUNCHAKU"))),
                new PhysicalExercise(20, ExerciseIntensity.HIGH));

        RegistrationResult result = useCase.register("DOJO-01", "SES-001", "PROP-PRIO-001", 45, exercises);

        assertFalse(result.accepted());
        assertEquals(Optional.of(RejectionReason.INTENSITY_NOT_ALLOWED), result.rejectionReason());
        assertTrue(proposalRepository.findById("PROP-PRIO-001").isEmpty());
    }
    
}