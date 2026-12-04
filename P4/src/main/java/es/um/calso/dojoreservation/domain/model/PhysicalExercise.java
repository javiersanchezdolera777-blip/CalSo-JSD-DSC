package es.um.calso.dojoreservation.domain.model;

import java.util.Objects;

public record PhysicalExercise(int durationMinutes, ExerciseIntensity intensity) implements Exercise {

    public PhysicalExercise {
        Objects.requireNonNull(intensity, "Exercise intensity is required");
    }
    
    @Override
    public boolean isIntensityAllowedFor(TrainingLevel level) {
        return level.allows(intensity);
    }
}