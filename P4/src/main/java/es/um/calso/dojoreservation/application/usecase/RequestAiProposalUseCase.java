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
            if (root.has("error")) {
                return RegistrationResult.reject(
                        RejectionReason.AI_SERVICE_UNAVAILABLE);
            }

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
	    }
    }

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
    
}
