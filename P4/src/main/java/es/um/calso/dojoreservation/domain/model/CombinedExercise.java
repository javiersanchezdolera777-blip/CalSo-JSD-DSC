
package es.um.calso.dojoreservation.domain.model;

import java.util.Objects;

public record CombinedExercise(
        TechnicalExercise technicalExercise,
        PhysicalExercise physicalExercise) implements Exercise {

    public CombinedExercise {
        Objects.requireNonNull(
                technicalExercise, "Technical exercise is required");
        Objects.requireNonNull(
                physicalExercise, "Physical exercise is required");

        if (technicalExercise.durationMinutes() <= 0) {
            throw new IllegalArgumentException(
                    "Technical component duration must be positive");
        }

        if (physicalExercise.durationMinutes() <= 0) {
            throw new IllegalArgumentException(
                    "Physical component duration must be positive");
        }
    }

    @Override
    public int durationMinutes() {
        return technicalExercise.durationMinutes()
                + physicalExercise.durationMinutes();
    }

    @Override
    public boolean isIntensityAllowedFor(TrainingLevel level) {
        return physicalExercise.isIntensityAllowedFor(level);
    }

    @Override
    public boolean areWeaponsAvailableIn(Dojo dojo) {
        return technicalExercise.areWeaponsAvailableIn(dojo);
    }
}
