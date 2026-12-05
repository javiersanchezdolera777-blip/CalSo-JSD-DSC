package es.um.calso.dojoreservation.domain.port;

import es.um.calso.dojoreservation.domain.model.TrainingProposal;
import java.util.Optional;

public interface TrainingProposalRepository {

    void save(TrainingProposal proposal);

    Optional<TrainingProposal> findById(String proposalId);
}