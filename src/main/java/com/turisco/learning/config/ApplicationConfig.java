package com.turisco.learning.config;

import com.turisco.learning.adapter.out.classifier.LocalSpeciesClassifier;
import com.turisco.learning.adapter.out.classifier.OpenAiSpeciesClassifier;
import com.turisco.learning.application.port.out.AnimalReportPort;
import com.turisco.learning.application.port.out.AnimalRepositoryPort;
import com.turisco.learning.application.port.out.SpeciesClassifierPort;
import com.turisco.learning.application.service.AnimalService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

/**
 * Wires the hexagon: this is the only place that knows which adapter plugs into which port.
 */
@Configuration
public class ApplicationConfig {

    @Bean
    public AnimalService animalService(AnimalRepositoryPort repository,
                                       SpeciesClassifierPort classifier,
                                       AnimalReportPort report) {
        return new AnimalService(repository, classifier, report);
    }

    /**
     * Uses OpenAI when OPENAI_API_KEY is set, and the local classifier otherwise.
     */
    @Bean
    public SpeciesClassifierPort speciesClassifier(@Value("${app.openai.api-key:}") String apiKey,
                                                   @Value("${app.openai.model:gpt-4o-mini}") String model,
                                                   RestClient.Builder restClientBuilder) {
        if (apiKey == null || apiKey.isBlank()) {
            return new LocalSpeciesClassifier();
        }
        return new OpenAiSpeciesClassifier(restClientBuilder, apiKey, model);
    }
}
