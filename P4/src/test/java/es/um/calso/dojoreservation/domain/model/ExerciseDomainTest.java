package es.um.calso.dojoreservation.domain.model;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import es.um.calso.dojoreservation.infrastructure.persistence.InMemoryDojoRepository;
import java.util.Set;
import org.junit.jupiter.api.Test;

class ExerciseDomainTest {

    private final Dojo dojo01 = new InMemoryDojoRepository().findById("DOJO-01").orElseThrow();

    @Test
    void testBeginnerLevelAllowsOnlyLowIntensity() {
        assertTrue(TrainingLevel.BEGINNER.allows(ExerciseIntensity.LOW));
        assertFalse(TrainingLevel.BEGINNER.allows(ExerciseIntensity.MEDIUM));
        assertFalse(TrainingLevel.BEGINNER.allows(ExerciseIntensity.HIGH));
    }

    @Test
    void testIntermediateLevelAllowsLowAndMediumIntensity() {
        assertTrue(TrainingLevel.INTERMEDIATE.allows(ExerciseIntensity.LOW));
        assertTrue(TrainingLevel.INTERMEDIATE.allows(ExerciseIntensity.MEDIUM));
        assertFalse(TrainingLevel.INTERMEDIATE.allows(ExerciseIntensity.HIGH));
    }

    @Test
    void testAdvancedLevelAllowsAllIntensities() {
        assertTrue(TrainingLevel.ADVANCED.allows(ExerciseIntensity.LOW));
        assertTrue(TrainingLevel.ADVANCED.allows(ExerciseIntensity.MEDIUM));
        assertTrue(TrainingLevel.ADVANCED.allows(ExerciseIntensity.HIGH));
    }

    @Test
    void testTechnicalExerciseAsExerciseValidatesWeaponsAndIgnoresIntensity() {
        Exercise available = new TechnicalExercise(25, Set.of(new Weapon("BO"), new Weapon("KATANA")));
        Exercise unarmed = new TechnicalExercise(15, Set.of());
        Exercise unavailable = new TechnicalExercise(20, Set.of(new Weapon("NUNCHAKU")));

        for (TrainingLevel level : TrainingLevel.values()) {
            assertTrue(available.isIntensityAllowedFor(level));
            assertTrue(unarmed.isIntensityAllowedFor(level));
            assertTrue(unavailable.isIntensityAllowedFor(level));
        }

        assertTrue(available.areWeaponsAvailableIn(dojo01));
        assertTrue(unarmed.areWeaponsAvailableIn(dojo01));
        assertFalse(unavailable.areWeaponsAvailableIn(dojo01));
    }

    @Test
    void testPhysicalExerciseAsExerciseValidatesIntensityAndIgnoresWeapons() {
        Exercise low = new PhysicalExercise(20, ExerciseIntensity.LOW);
        Exercise medium = new PhysicalExercise(20, ExerciseIntensity.MEDIUM);
        Exercise high = new PhysicalExercise(20, ExerciseIntensity.HIGH);

        assertTrue(low.areWeaponsAvailableIn(dojo01));
        assertTrue(medium.areWeaponsAvailableIn(dojo01));
        assertTrue(high.areWeaponsAvailableIn(dojo01));

        assertTrue(low.isIntensityAllowedFor(TrainingLevel.BEGINNER));
        assertFalse(medium.isIntensityAllowedFor(TrainingLevel.BEGINNER));
        assertTrue(medium.isIntensityAllowedFor(TrainingLevel.INTERMEDIATE));
        assertFalse(high.isIntensityAllowedFor(TrainingLevel.INTERMEDIATE));
        assertTrue(high.isIntensityAllowedFor(TrainingLevel.ADVANCED));
    }

    @Test
    void testDomainConstructorsRejectNullRequiredFields() {
        assertThrows(NullPointerException.class, () -> new TechnicalExercise(20, null));
        assertThrows(NullPointerException.class, () -> new PhysicalExercise(20, null));
        assertThrows(
                NullPointerException.class,
                () -> new TrainingProposal("PROP-NULL", "DOJO-01", "SES-001", 20, null));
    }
}