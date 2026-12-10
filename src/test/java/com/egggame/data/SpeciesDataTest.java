package com.egggame.data;

import com.egggame.battle.Abilities;
import com.egggame.model.Rarity;
import com.egggame.model.Species;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SpeciesDataTest {
    private final SpeciesData data = new SpeciesData();

    @Test
    void speciesData_containsAllSpecies() {
        assertEquals(10, data.getTotalCount());
    }

    @Test
    void speciesData_hasAgreedRarityDistribution() {
        assertEquals(4, countByRarity(Rarity.COMMON));
        assertEquals(3, countByRarity(Rarity.RARE));
        assertEquals(2, countByRarity(Rarity.EPIC));
        assertEquals(1, countByRarity(Rarity.LEGENDARY));
    }

    @Test
    void everySpecies_hasFourSingleWordTraits() {
        for (Species species : data.getAllSpecies()) {
            List<String> traits = species.getAvailableTraits();
            assertEquals(4, traits.size(), species.getId());
            for (String trait : traits) {
                assertFalse(trait.isBlank(), species.getId());
                assertFalse(trait.contains(" "), "Черта должна быть одним словом: " + trait);
            }
        }
    }

    @Test
    void everySpecies_hasShortBehaviourDescription() {
        for (Species species : data.getAllSpecies()) {
            int words = species.getDescription().trim().split("\\s+").length;
            assertTrue(words >= 2 && words <= 4,
                    species.getId() + ": описание должно быть 2–4 слова, а не " + words);
        }
    }

    @Test
    void everySpecies_hasPassiveAndActiveAbility() {
        for (Species species : data.getAllSpecies()) {
            assertTrue(species.hasPassive(), species.getId());
            assertTrue(species.hasActiveAbility(), species.getId());
            assertNotNull(Abilities.get(species.getActiveAbilityId()), species.getId());
        }
    }

    private long countByRarity(Rarity rarity) {
        return data.getAllSpecies().stream().filter(s -> s.getRarity() == rarity).count();
    }
}
