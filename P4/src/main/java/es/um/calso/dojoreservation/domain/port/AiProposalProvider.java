package es.um.calso.dojoreservation.domain.port;

import es.um.calso.dojoreservation.domain.model.Dojo;
import es.um.calso.dojoreservation.domain.model.TrainingSession;

@FunctionalInterface
public interface AiProposalProvider {

    String requestProposal(Dojo dojo, TrainingSession session);
}
