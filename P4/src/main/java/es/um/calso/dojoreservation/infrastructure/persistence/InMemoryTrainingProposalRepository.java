package es.um.calso.dojoreservation.infrastructure.persistence;

import es.um.calso.dojoreservation.domain.model.TrainingProposal;
import es.um.calso.dojoreservation.domain.port.TrainingProposalRepository;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public class InMemoryTrainingProposalRepository implements TrainingProposalRepository {

    private final Map<String, TrainingProposal> proposals = new HashMap<>();

    @Override
    public void save(TrainingProposal proposal) {
        proposals.put(proposal.id(), proposal);
    }

    @Override
    public Optional<TrainingProposal> findById(String proposalId) {
        return Optional.ofNullable(proposals.get(proposalId));
    }
}