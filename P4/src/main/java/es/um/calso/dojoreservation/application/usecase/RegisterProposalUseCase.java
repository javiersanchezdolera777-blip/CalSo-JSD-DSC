package es.um.calso.dojoreservation.application.usecase;

import es.um.calso.dojoreservation.domain.model.Dojo;
import es.um.calso.dojoreservation.domain.model.Exercise;
import es.um.calso.dojoreservation.domain.model.RejectionReason;
import es.um.calso.dojoreservation.domain.model.TrainingProposal;
import es.um.calso.dojoreservation.domain.model.TrainingSession;
import es.um.calso.dojoreservation.domain.port.DojoRepository;
import es.um.calso.dojoreservation.domain.port.TrainingProposalRepository;
import java.util.List;
import java.util.Optional;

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

        Optional<RejectionReason> durationError = validateGlobalDuration(durationMinutes, session);
        if (durationError.isPresent()) {
            return RegistrationResult.reject(durationError.get());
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

        Optional<RejectionReason> validationError = validateGlobalDuration(durationMinutes, session)
                .or(() -> validateExercises(durationMinutes, exercises, dojo, session));
        if (validationError.isPresent()) {
            return RegistrationResult.reject(validationError.get());
        }

        TrainingProposal proposal =
                new TrainingProposal(proposalId, dojoId, sessionId, durationMinutes, exercises);
        proposalRepository.save(proposal);
        return RegistrationResult.accept();
    }

    private Optional<RejectionReason> validateGlobalDuration(int durationMinutes, TrainingSession session) {
        if (durationMinutes <= 0) {
            return Optional.of(RejectionReason.INVALID_PROPOSAL_DURATION);
        }
        if (durationMinutes > session.maximumDurationMinutes()) {
            return Optional.of(RejectionReason.PROPOSAL_EXCEEDS_AVAILABLE_DURATION);
        }
        return Optional.empty();
    }

    private Optional<RejectionReason> validateExercises(
            int declaredDuration, List<Exercise> exercises, Dojo dojo, TrainingSession session) {
        if (exercises == null || exercises.isEmpty()) {
            return Optional.of(RejectionReason.EXERCISES_REQUIRED);
        }
        if (exercises.stream().anyMatch(e -> e.durationMinutes() <= 0)) {
            return Optional.of(RejectionReason.INVALID_EXERCISE_DURATION);
        }
        int totalDuration = exercises.stream()
                .mapToInt(Exercise::durationMinutes)
                .sum();
        if (totalDuration != declaredDuration) {
            return Optional.of(RejectionReason.EXERCISE_DURATION_MISMATCH);
        }
        if (exercises.stream().anyMatch(e -> !e.isIntensityAllowedFor(session.level()))) {
            return Optional.of(RejectionReason.INTENSITY_NOT_ALLOWED);
        }
        if (exercises.stream().anyMatch(e -> !e.areWeaponsAvailableIn(dojo))) {
            return Optional.of(RejectionReason.REQUIRED_WEAPON_UNAVAILABLE);
        }
        return Optional.empty();
    }
}