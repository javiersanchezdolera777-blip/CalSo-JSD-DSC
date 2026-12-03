package es.um.calso.dojoreservation.application.usecase;

import es.um.calso.dojoreservation.domain.model.Dojo;
import es.um.calso.dojoreservation.domain.model.TrainingSession;
import es.um.calso.dojoreservation.domain.port.DojoRepository;

public class RegisterProposalUseCase {

    private final DojoRepository dojoRepository;

    public RegisterProposalUseCase(DojoRepository dojoRepository) {
        this.dojoRepository = dojoRepository;
    }

    public boolean register(String dojoId, String sessionId, String proposalId, int durationMinutes) {
        Dojo dojo = dojoRepository.findById(dojoId).orElseThrow();
        TrainingSession session = dojo.findSessionById(sessionId).orElseThrow();
        return durationMinutes <= session.maximumDurationMinutes();
    }
}