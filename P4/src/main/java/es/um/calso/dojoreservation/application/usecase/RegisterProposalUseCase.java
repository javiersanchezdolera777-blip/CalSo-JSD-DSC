package es.um.calso.dojoreservation.application.usecase;

import es.um.calso.dojoreservation.domain.model.Dojo;
import es.um.calso.dojoreservation.domain.model.Exercise;
import es.um.calso.dojoreservation.domain.model.RejectionReason;
import es.um.calso.dojoreservation.domain.model.TrainingProposal;
import es.um.calso.dojoreservation.domain.model.TrainingSession;
import es.um.calso.dojoreservation.domain.port.DojoRepository;
import es.um.calso.dojoreservation.domain.port.TrainingProposalRepository;
import java.util.List;
import es.um.calso.dojoreservation.domain.model.TechnicalExercise;
import es.um.calso.dojoreservation.domain.model.ExerciseIntensity;
import es.um.calso.dojoreservation.domain.model.PhysicalExercise;
import es.um.calso.dojoreservation.domain.model.TrainingLevel;

public class RegisterProposalUseCase {

    private final DojoRepository dojoRepository;
    private final TrainingProposalRepository proposalRepository;

    public RegisterProposalUseCase(
            DojoRepository dojoRepository,
            TrainingProposalRepository proposalRepository) {
        this.dojoRepository = dojoRepository;
        this.proposalRepository = proposalRepository;
    }

    public RegistrationResult register(
            String dojoId, String sessionId, String proposalId, int durationMinutes) {
        Dojo dojo = dojoRepository.findById(dojoId).orElseThrow();
        TrainingSession session = dojo.findSessionById(sessionId).orElseThrow();

        if (durationMinutes <= 0) {
            return RegistrationResult.reject(RejectionReason.INVALID_PROPOSAL_DURATION);
        }
        if (durationMinutes > session.maximumDurationMinutes()) {
            return RegistrationResult.reject(RejectionReason.PROPOSAL_EXCEEDS_AVAILABLE_DURATION);
        }

        TrainingProposal proposal = new TrainingProposal(proposalId, dojoId, sessionId, durationMinutes);
        proposalRepository.save(proposal);
        return RegistrationResult.accept();
    }

    public RegistrationResult register(
            String dojoId,
            String sessionId,
            String proposalId,
            int durationMinutes,
            List<Exercise> exercises) {
        Dojo dojo = dojoRepository.findById(dojoId).orElseThrow();
        TrainingSession session = dojo.findSessionById(sessionId).orElseThrow();

        if (durationMinutes <= 0) {
            return RegistrationResult.reject(RejectionReason.INVALID_PROPOSAL_DURATION);
        }
        if (durationMinutes > session.maximumDurationMinutes()) {
            return RegistrationResult.reject(RejectionReason.PROPOSAL_EXCEEDS_AVAILABLE_DURATION);
        }
        if (exercises == null || exercises.isEmpty()) {
            return RegistrationResult.reject(RejectionReason.EXERCISES_REQUIRED);
        }
        if (exercises.stream().anyMatch(e -> e.durationMinutes() <= 0)) {
            return RegistrationResult.reject(RejectionReason.INVALID_EXERCISE_DURATION);
        }
        
        int totalExercisesDuration = exercises.stream()
                .mapToInt(Exercise::durationMinutes)
                .sum();
        if (totalExercisesDuration != durationMinutes) {
            return RegistrationResult.reject(RejectionReason.EXERCISE_DURATION_MISMATCH);
        }
        for (Exercise exercise : exercises) {
            if (exercise instanceof PhysicalExercise physical
                    && !isIntensityAllowed(session.level(), physical.intensity())) {
                return RegistrationResult.reject(RejectionReason.INTENSITY_NOT_ALLOWED);
            }
        }
        for (Exercise exercise : exercises) {
            if (exercise instanceof TechnicalExercise technical
                    && !dojo.weapons().containsAll(technical.requiredWeapons())) {
                return RegistrationResult.reject(RejectionReason.REQUIRED_WEAPON_UNAVAILABLE);
            }
        }

        TrainingProposal proposal =
                new TrainingProposal(proposalId, dojoId, sessionId, durationMinutes, exercises);
        proposalRepository.save(proposal);
        return RegistrationResult.accept();
    }

    private boolean isIntensityAllowed(TrainingLevel level, ExerciseIntensity intensity) {
        return switch (level) {
            case BEGINNER -> intensity == ExerciseIntensity.LOW;
            case INTERMEDIATE -> intensity != ExerciseIntensity.HIGH;
            case ADVANCED -> true;
        };
    
    }
}