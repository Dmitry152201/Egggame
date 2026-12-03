package com.egggame.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

class SpeciesTest {
<<<<<<< HEAD
    @Test
    void species_creation_correct() {
        Species species = new Species(
                "mouse", "Сырный Мышонок", Rarity.COMMON, "Обожает сыр.", "pets/mouse.jpg",
                List.of("Любит сыр"), 30, 5, 1, null, null
        );
=======

    private Species species;

    /**
     * Подготовка общих данных перед каждым тестом (Слайд 23).
     */
    @BeforeEach
    void setUp() {
        species = new Species("mouse", "Сырный Мышонок", Rarity.COMMON,
                "Обожает сыр.", "pets/mouse.jpg");
    }

    /**
     * Проверяет, что конструктор правильно сохраняет все переданные значения.
     */
    @Test
    void testSpeciesCreation_storesCorrectValues() {
>>>>>>> origin/main
        assertEquals("mouse", species.getId());
        assertEquals(30, species.getBaseHp());
        assertFalse(species.hasPassive());
    }
}