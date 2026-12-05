package es.um.calso.dojoreservation.domain.model;

// Nivel previamente asignado al grupo de una sesión programada. 
public enum TrainingLevel {
    BEGINNER,
    INTERMEDIATE,
    ADVANCED;

    public boolean allows(ExerciseIntensity intensity) {
        return switch (this) {
            case BEGINNER -> intensity == ExerciseIntensity.LOW;
            case INTERMEDIATE -> intensity != ExerciseIntensity.HIGH;
            case ADVANCED -> true;
        };
    }
}