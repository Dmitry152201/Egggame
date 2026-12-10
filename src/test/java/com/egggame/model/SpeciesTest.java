package com.egggame.model;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

class SpeciesTest {
    @Test
    void species_creation_correct() {
        Species species = new Species(
                "cheese_mouse", "Сырный Мышонок", Rarity.COMMON, "Обожает сыр.", "pets/mouse.jpg",
                List.of("Любит сыр"), 30, 5, 1, null, null
        );
        assertEquals("cheese_mouse", species.getId());
        assertEquals(30, species.getBaseHp());
        assertFalse(species.hasPassive());
    }
}