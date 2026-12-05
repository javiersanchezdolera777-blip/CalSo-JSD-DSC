
package es.um.calso.dojoreservation.domain.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import es.um.calso.dojoreservation.infrastructure.persistence.InMemoryDojoRepository;
import java.util.Set;
import org.junit.jupiter.api.Test;

class CombinedExerciseTest {

    private final Dojo dojo01 =
            new InMemoryDojoRepository().findById("DOJO-01").orElseThrow();

    private CombinedExercise createCombined(
            int technicalDuration,
            String weaponName,
            int physicalDuration,
            ExerciseIntensity intensity) {

        return new CombinedExercise(
                new TechnicalExercise(
                        technicalDuration,
                        Set.of(new Weapon(weaponName))),
                new PhysicalExercise(physicalDuration, intensity));
    }
    

    @Test
    void testCombinedExerciseAsExerciseReturnsSumOfComponentDurations() {

        Exercise combined = createCombined(
                15, "BO", 15, ExerciseIntensity.LOW);

        assertEquals(30, combined.durationMinutes());
    }

    @Test
    void testCombinedExerciseAsExerciseDelegatesIntensityValidationToPhysicalComponent() {

        Exercise lowIntensity = createCombined(
                15, "BO", 15, ExerciseIntensity.LOW);

        Exercise highIntensity = createCombined(
                15, "BO", 15, ExerciseIntensity.HIGH);

        assertTrue(lowIntensity.isIntensityAllowedFor(TrainingLevel.BEGINNER));
        assertFalse(highIntensity.isIntensityAllowedFor(TrainingLevel.BEGINNER));
    }

    @Test
    void testCombinedExerciseAsExerciseDelegatesWeaponValidationToTechnicalComponent() {

        Exercise availableWeapon = createCombined(
                15, "BO", 15, ExerciseIntensity.LOW);

        Exercise unavailableWeapon = createCombined(
                15, "NUNCHAKU", 15, ExerciseIntensity.LOW);

        assertTrue(availableWeapon.areWeaponsAvailableIn(dojo01));
        assertFalse(unavailableWeapon.areWeaponsAvailableIn(dojo01));
    }

    @Test
    void testCombinedExerciseRejectsNonPositiveComponentDurations() {

        assertThrows(
                IllegalArgumentException.class,
                () -> createCombined(0, "BO", 15, ExerciseIntensity.LOW));

        assertThrows(
                IllegalArgumentException.class,
                () -> createCombined(15, "BO", 0, ExerciseIntensity.LOW));
    }

	@Test
	void testGivenCombinedExerciseWith15And15MinutesWhenCreateThenAccepted() {
	
	    CombinedExercise combined = createCombined(
	            15, "BO", 15, ExerciseIntensity.LOW);
	
	    assertEquals(30, combined.durationMinutes());
	}
	
	@Test
	void testGivenCombinedExerciseWith12And18MinutesWhenCreateThenAccepted() {
	
	    CombinedExercise combined = createCombined(
	            12, "BO", 18, ExerciseIntensity.LOW);
	
	    assertEquals(30, combined.durationMinutes());
	}
	
	@Test
	void testGivenCombinedExerciseWith18And12MinutesWhenCreateThenAccepted() {
	
	    CombinedExercise combined = createCombined(
	            18, "BO", 12, ExerciseIntensity.LOW);
	
	    assertEquals(30, combined.durationMinutes());
	}
	
	@Test
	void testGivenCombinedExerciseWith11And19MinutesWhenCreateThenRejected() {
	
		assertThrows(
		        UnbalancedCombinedExerciseException.class,
	            () -> createCombined(11, "BO", 19, ExerciseIntensity.LOW));
	}
	
	@Test
	void testGivenCombinedExerciseWith19And11MinutesWhenCreateThenRejected() {
	
		assertThrows(
		        UnbalancedCombinedExerciseException.class,
	            () -> createCombined(19, "BO", 11, ExerciseIntensity.LOW));
	}

}

