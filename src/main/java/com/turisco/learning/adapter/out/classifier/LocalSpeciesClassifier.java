package com.turisco.learning.adapter.out.classifier;

import com.turisco.learning.application.port.out.SpeciesClassifierPort;

import java.util.Locale;
import java.util.Map;

/**
 * Outbound adapter used when no OpenAI key is configured.
 * It lets anyone run the project without an external account.
 */
public class LocalSpeciesClassifier implements SpeciesClassifierPort {

    static final String UNKNOWN = "Unclassified";

    private static final Map<String, String> KNOWN_SPECIES = Map.of(
            "lion", "Panthera leo",
            "tiger", "Panthera tigris",
            "elephant", "Loxodonta africana",
            "giraffe", "Giraffa camelopardalis",
            "zebra", "Equus quagga",
            "penguin", "Aptenodytes forsteri",
            "wolf", "Canis lupus",
            "jaguar", "Panthera onca"
    );

    @Override
    public String classify(String animalName) {
        if (animalName == null) {
            return UNKNOWN;
        }
        return KNOWN_SPECIES.getOrDefault(animalName.trim().toLowerCase(Locale.ROOT), UNKNOWN);
    }
}
