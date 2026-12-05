package es.um.calso.dojoreservation.domain.model;

public class UnbalancedCombinedExerciseException
        extends IllegalArgumentException {

    private static final long serialVersionUID = 1L;

    public UnbalancedCombinedExerciseException() {
        super("Combined exercise components must represent between 40% and 60%");
    }
}