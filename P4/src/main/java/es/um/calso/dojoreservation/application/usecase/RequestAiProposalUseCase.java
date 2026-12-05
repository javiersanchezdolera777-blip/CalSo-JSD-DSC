package es.um.calso.dojoreservation.application.usecase;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import es.um.calso.dojoreservation.domain.model.RejectionReason;

import es.um.calso.dojoreservation.domain.model.Dojo;
import es.um.calso.dojoreservation.domain.model.Exercise;
import es.um.calso.dojoreservation.domain.model.ExerciseIntensity;
import es.um.calso.dojoreservation.domain.model.PhysicalExercise;
import es.um.calso.dojoreservation.domain.model.TechnicalExercise;
import es.um.calso.dojoreservation.domain.model.TrainingSession;
import es.um.calso.dojoreservation.domain.model.Weapon;
import es.um.calso.dojoreservation.domain.port.AiProposalProvider;
import es.um.calso.dojoreservation.domain.port.DojoRepository;
import es.um.calso.dojoreservation.domain.port.TrainingProposalRepository;
import es.um.calso.dojoreservation.domain.model.RejectionReason;
import es.um.calso.dojoreservation.domain.model.CombinedExercise;
import es.um.calso.dojoreservation.domain.model.UnbalancedCombinedExerciseException;
import java.util.Optional;



public class RequestAiProposalUseCase {

    private final DojoRepository dojoRepository;
    private final AiProposalProvider aiProposalProvider;
    private final RegisterProposalUseCase registerProposalUseCase;
    private final ObjectMapper objectMapper;

    public RequestAiProposalUseCase(
            DojoRepository dojoRepository,
            TrainingProposalRepository proposalRepository,
            AiProposalProvider aiProposalProvider) {

        this.dojoRepository = dojoRepository;
        this.aiProposalProvider = aiProposalProvider;
        this.registerProposalUseCase =
                new RegisterProposalUseCase(dojoRepository, proposalRepository);
        this.objectMapper = new ObjectMapper();
    }

    public RegistrationResult request(String dojoId, String sessionId) {

        Dojo dojo = dojoRepository.findById(dojoId).orElseThrow();
        TrainingSession session = dojo.findSessionById(sessionId).orElseThrow();

        String response = aiProposalProvider.requestProposal(dojo, session);
        try {
            JsonNode root = objectMapper.readTree(response);

            if (root == null || !root.isObject()) {
                return RegistrationResult.reject(
                        RejectionReason.EXTERNAL_RESPONSE_INVALID);
            }

            if (root.has("error")) {
                return RegistrationResult.reject(
                        RejectionReason.AI_SERVICE_UNAVAILABLE);
            }

            // Primero comprobamos duración global y estructura.
            Optional<RejectionReason> validationError =
                    validateProposalStructure(root, session);

            if (validationError.isPresent()) {
                return RegistrationResult.reject(validationError.get());
            }

            // Solo construimos los ejercicios cuando la estructura es válida.
            String proposalId = root.path("proposalId").asText();
            int durationMinutes = root.path("durationMinutes").asInt();

            List<Exercise> exercises = parseExercises(root.path("exercises"));

            return registerProposalUseCase.register(
                    dojoId, sessionId, proposalId, durationMinutes, exercises);

        } catch (UnbalancedCombinedExerciseException exception) {
            return RegistrationResult.reject(
                    RejectionReason.COMBINED_EXERCISE_UNBALANCED);

        } catch (JsonProcessingException exception) {
            return RegistrationResult.reject(
                    RejectionReason.EXTERNAL_RESPONSE_INVALID);

        } catch (IllegalArgumentException exception) {
            return RegistrationResult.reject(
                    RejectionReason.EXTERNAL_RESPONSE_INVALID);
        }}

    private List<Exercise> parseExercises(JsonNode exercisesNode) {

        List<Exercise> exercises = new ArrayList<>();

        for (JsonNode exerciseNode : exercisesNode) {

            String type = exerciseNode.path("type").asText();
            int duration = exerciseNode.path("durationMinutes").asInt();

            switch (type) {
                case "TECHNICAL" -> {
                    Set<Weapon> weapons = new HashSet<>();

                    for (JsonNode weaponNode : exerciseNode.path("requiredWeapons")) {
                        weapons.add(new Weapon(weaponNode.asText()));
                    }

                    exercises.add(new TechnicalExercise(duration, weapons));
                }

                case "PHYSICAL" -> {
                    ExerciseIntensity intensity = ExerciseIntensity.valueOf(
                            exerciseNode.path("intensity").asText());

                    exercises.add(new PhysicalExercise(duration, intensity));
                }

				case "COMBINED" -> {
				    JsonNode technicalNode = exerciseNode.path("technical");
				    JsonNode physicalNode = exerciseNode.path("physical");
				
				    Set<Weapon> requiredWeapons = new HashSet<>();
				
				    for (JsonNode weaponNode : technicalNode.path("requiredWeapons")) {
				        requiredWeapons.add(new Weapon(weaponNode.asText()));
				    }
				
				    TechnicalExercise technicalExercise = new TechnicalExercise(
				            technicalNode.path("durationMinutes").asInt(),
				            requiredWeapons);
				
				    PhysicalExercise physicalExercise = new PhysicalExercise(
				            physicalNode.path("durationMinutes").asInt(),
				            ExerciseIntensity.valueOf(
				                    physicalNode.path("intensity").asText()));
				
				    exercises.add(new CombinedExercise(
				            technicalExercise,
				            physicalExercise));
				}


                default -> throw new IllegalArgumentException(
                        "Unsupported exercise type: " + type);
            }
        }

        return exercises;
    }
    private Optional<RejectionReason> validateProposalStructure(
            JsonNode root, TrainingSession session) {

        // 1. Validar duración global.
        JsonNode proposalDurationNode = root.get("durationMinutes");

        if (!isInteger(proposalDurationNode)) {
            return Optional.of(RejectionReason.EXTERNAL_RESPONSE_INVALID);
        }

        int proposalDuration = proposalDurationNode.asInt();

        if (proposalDuration <= 0) {
            return Optional.of(RejectionReason.INVALID_PROPOSAL_DURATION);
        }

        if (proposalDuration > session.maximumDurationMinutes()) {
            return Optional.of(
                    RejectionReason.PROPOSAL_EXCEEDS_AVAILABLE_DURATION);
        }

        // 2. Comprobar que hay ejercicios.
        JsonNode exercisesNode = root.get("exercises");

        if (exercisesNode == null || exercisesNode.isNull()
                || (exercisesNode.isArray() && exercisesNode.size() == 0)) {
            return Optional.of(RejectionReason.EXERCISES_REQUIRED);
        }

        if (!exercisesNode.isArray()) {
            return Optional.of(RejectionReason.EXTERNAL_RESPONSE_INVALID);
        }

        long totalDuration = 0L;
        boolean combinedDurationMismatch = false;

        // 3. Validar las duraciones de todos los ejercicios y componentes.
        for (JsonNode exerciseNode : exercisesNode) {

            if (!exerciseNode.isObject()) {
                return Optional.of(RejectionReason.EXTERNAL_RESPONSE_INVALID);
            }

            JsonNode typeNode = exerciseNode.get("type");
            JsonNode exerciseDurationNode = exerciseNode.get("durationMinutes");

            if (typeNode == null || !typeNode.isTextual()
                    || !isInteger(exerciseDurationNode)) {
                return Optional.of(RejectionReason.EXTERNAL_RESPONSE_INVALID);
            }

            String type = typeNode.asText();
            int exerciseDuration = exerciseDurationNode.asInt();

            if (exerciseDuration <= 0) {
                return Optional.of(RejectionReason.INVALID_EXERCISE_DURATION);
            }

            if ("TECHNICAL".equals(type)) {

                JsonNode weaponsNode = exerciseNode.get("requiredWeapons");

                if (weaponsNode == null || !weaponsNode.isArray()) {
                    return Optional.of(RejectionReason.EXTERNAL_RESPONSE_INVALID);
                }

            } else if ("PHYSICAL".equals(type)) {

                JsonNode intensityNode = exerciseNode.get("intensity");

                if (intensityNode == null || !intensityNode.isTextual()) {
                    return Optional.of(RejectionReason.EXTERNAL_RESPONSE_INVALID);
                }

            } else if ("COMBINED".equals(type)) {

                JsonNode technicalNode = exerciseNode.get("technical");
                JsonNode physicalNode = exerciseNode.get("physical");

                if (technicalNode == null || !technicalNode.isObject()
                        || physicalNode == null || !physicalNode.isObject()) {
                    return Optional.of(RejectionReason.EXTERNAL_RESPONSE_INVALID);
                }

                JsonNode technicalDurationNode =
                        technicalNode.get("durationMinutes");
                JsonNode physicalDurationNode =
                        physicalNode.get("durationMinutes");

                JsonNode weaponsNode = technicalNode.get("requiredWeapons");
                JsonNode intensityNode = physicalNode.get("intensity");

                if (!isInteger(technicalDurationNode)
                        || !isInteger(physicalDurationNode)
                        || weaponsNode == null || !weaponsNode.isArray()
                        || intensityNode == null || !intensityNode.isTextual()) {
                    return Optional.of(RejectionReason.EXTERNAL_RESPONSE_INVALID);
                }

                int technicalDuration = technicalDurationNode.asInt();
                int physicalDuration = physicalDurationNode.asInt();

                if (technicalDuration <= 0 || physicalDuration <= 0) {
                    return Optional.of(RejectionReason.INVALID_EXERCISE_DURATION);
                }

                long componentDuration =
                        (long) technicalDuration + physicalDuration;

                if (componentDuration != exerciseDuration) {
                    combinedDurationMismatch = true;
                }

            } else {
                return Optional.of(RejectionReason.EXTERNAL_RESPONSE_INVALID);
            }

            totalDuration += exerciseDuration;
        }

        // 4. Comprobar las sumas cuando ya sabemos que todas las duraciones
        // son positivas.
        if (combinedDurationMismatch || totalDuration != proposalDuration) {
            return Optional.of(RejectionReason.EXERCISE_DURATION_MISMATCH);
        }

        return Optional.empty();
    }

    private boolean isInteger(JsonNode node) {
        return node != null && node.isIntegralNumber() && node.canConvertToInt();
    }
    
}
