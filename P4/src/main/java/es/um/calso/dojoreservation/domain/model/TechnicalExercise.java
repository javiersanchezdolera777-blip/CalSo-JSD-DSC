package es.um.calso.dojoreservation.domain.model;

import java.util.Objects;
import java.util.Set;

public record TechnicalExercise(int durationMinutes, Set<Weapon> requiredWeapons) implements Exercise {

    public TechnicalExercise {
        Objects.requireNonNull(requiredWeapons, "Required weapons set cannot be null");
        requiredWeapons = Set.copyOf(requiredWeapons);
    }
    
    @Override
    public boolean areWeaponsAvailableIn(Dojo dojo) {
        return dojo.weapons().containsAll(requiredWeapons);
    }
}