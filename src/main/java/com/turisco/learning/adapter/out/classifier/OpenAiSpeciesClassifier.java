package com.turisco.learning.adapter.out.classifier;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.turisco.learning.application.port.out.SpeciesClassifierPort;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.MediaType;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.util.List;
import java.util.Map;

/**
 * Outbound adapter that asks the OpenAI Chat Completions API for the species name.
 * Used only when OPENAI_API_KEY is set. Falls back to the local classifier on any error.
 */
public class OpenAiSpeciesClassifier implements SpeciesClassifierPort {

    private static final Logger log = LoggerFactory.getLogger(OpenAiSpeciesClassifier.class);

    private static final String SYSTEM_PROMPT = """
            You classify animals for a zoo database.
            Answer only with the scientific species name of the animal the user gives you,
            for example: Panthera leo. Do not add any other words.
            """;

    private final RestClient restClient;
    private final String model;
    private final SpeciesClassifierPort fallback = new LocalSpeciesClassifier();

    public OpenAiSpeciesClassifier(RestClient.Builder builder, String apiKey, String model) {
        this.restClient = builder
                .baseUrl("https://api.openai.com/v1")
                .defaultHeader("Authorization", "Bearer " + apiKey)
                .build();
        this.model = model;
    }

    @Override
    public String classify(String animalName) {
        Map<String, Object> request = Map.of(
                "model", model,
                "max_tokens", 20,
                "messages", List.of(
                        Map.of("role", "system", "content", SYSTEM_PROMPT),
                        Map.of("role", "user", "content", animalName)
                )
        );
        try {
            ChatResponse response = restClient.post()
                    .uri("/chat/completions")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(request)
                    .retrieve()
                    .body(ChatResponse.class);
            if (response == null || response.choices() == null || response.choices().isEmpty()) {
                return fallback.classify(animalName);
            }
            String species = response.choices().get(0).message().content();
            return species == null || species.isBlank() ? fallback.classify(animalName) : species.trim();
        } catch (RestClientException e) {
            log.warn("OpenAI classification failed, using the local classifier: {}", e.getMessage());
            return fallback.classify(animalName);
        }
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    record ChatResponse(List<Choice> choices) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    record Choice(Message message) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    record Message(String content) {
    }
}
