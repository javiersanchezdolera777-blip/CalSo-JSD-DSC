package es.um.calso.dojoreservation.domain.model;

import java.util.List;
import java.util.Objects;

public record TrainingProposal(
        String id, String dojoId, String sessionId, int durationMinutes, List<Exercise> exercises) {

    public TrainingProposal(String id, String dojoId, String sessionId, int durationMinutes) {
        this(id, dojoId, sessionId, durationMinutes, List.of());
    }

    public TrainingProposal {
        Objects.requireNonNull(exercises, "Exercises list cannot be null");
        exercises = List.copyOf(exercises);
    }
}