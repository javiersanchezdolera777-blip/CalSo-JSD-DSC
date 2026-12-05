package es.um.calso.dojoreservation.domain.model;

public interface Exercise {
    int durationMinutes();
    
    default boolean isIntensityAllowedFor(TrainingLevel level) {
        return true;
    }

    default boolean areWeaponsAvailableIn(Dojo dojo) {
        return true;
    }
}