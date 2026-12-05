package es.um.calso.dojoreservation.application.usecase;

import es.um.calso.dojoreservation.domain.model.RejectionReason;
import java.util.Optional;

public record RegistrationResult(boolean accepted, Optional<RejectionReason> rejectionReason) {

    public static RegistrationResult accept() {
        return new RegistrationResult(true, Optional.empty());
    }

    public static RegistrationResult reject(RejectionReason reason) {
        return new RegistrationResult(false, Optional.of(reason));
    }
}