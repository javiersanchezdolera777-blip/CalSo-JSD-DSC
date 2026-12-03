package es.um.calso.dojoreservation.application.usecase;

import es.um.calso.dojoreservation.domain.model.Dojo;
import es.um.calso.dojoreservation.domain.model.TrainingProposal;
import es.um.calso.dojoreservation.domain.model.TrainingSession;
import es.um.calso.dojoreservation.domain.port.DojoRepository;
import es.um.calso.dojoreservation.domain.port.TrainingProposalRepository;

public class RegisterProposalUseCase {

    private final DojoRepository dojoRepository;
    private final TrainingProposalRepository proposalRepository;

    public RegisterProposalUseCase(
            DojoRepository dojoRepository,
            TrainingProposalRepository proposalRepository) {
        this.dojoRepository = dojoRepository;
        this.proposalRepository = proposalRepository;
    }

    public boolean register(String dojoId, String sessionId, String proposalId, int durationMinutes) {
        Dojo dojo = dojoRepository.findById(dojoId).orElseThrow();
        TrainingSession session = dojo.findSessionById(sessionId).orElseThrow();
        if (durationMinutes > 0 && durationMinutes <= session.maximumDurationMinutes()) {
            TrainingProposal proposal = new TrainingProposal(proposalId, dojoId, sessionId, durationMinutes);
            proposalRepository.save(proposal);
            return true;
        }
        return false;
    }
}