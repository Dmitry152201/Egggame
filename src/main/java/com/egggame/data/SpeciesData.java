package com.egggame.data;

import com.egggame.battle.Abilities;
import com.egggame.model.Rarity;
import com.egggame.model.Species;

import java.util.List;
import java.util.Optional;

/**
 * Каталог всех видов питомцев.
 * 4 обычных, 3 редких, 2 эпических и 1 легендарный.
 */
public class SpeciesData {
    private final List<Species> allSpecies;

    public SpeciesData() {
        this.allSpecies = List.of(
                // --- Обычные ---
                new Species("cheese_mouse", "Сырный Мышонок", Rarity.COMMON, "Любит сыр",
                        "pets/cheese_mouse.jpg",
                        List.of("Сыролюб", "Запасливый", "Трусливый", "Гордый"),
                        30, 5, 1,
                        "Чуткий слух", "10% шанс уклониться от атаки.",
                        Abilities.MOUSE_HOLE),

                new Species("cat_fisherman", "Кот-Рыболов", Rarity.COMMON, "Ловит рыбу гарпуном",
                        "pets/cat_fisherman.jpg",
                        List.of("Невозмутимый", "Молчаливый", "Наблюдательный", "Нелюдимый"),
                        40, 8, 2,
                        "Хладнокровие", "20% шанс уклониться от атаки.",
                        Abilities.PRECISE_CLAW),

                new Species("penguin_aristocrat", "Пингвин-Аристократ", Rarity.COMMON, "Соблюдает дресс-код",
                        "pets/penguin_aristocrat.jpg",
                        List.of("Франтоватый", "Чопорный", "Привередливый", "Брезгливый"),
                        35, 9, 2,
                        "Светский лев", "20% шанс нанести двойной урон обычной атакой.",
                        Abilities.ARISTOCRATIC_LUNGE),

                new Species("wasp_bartender", "Оса-Бармен", Rarity.COMMON, "Смешивает коктейли",
                        "pets/wasp_bartender.jpg",
                        List.of("Общительная", "Жужжащая", "Забывчивая", "Щедрая"),
                        35, 7, 2,
                        "Пчелиный характер", "15% шанс контратаковать на 50% атаки.",
                        Abilities.STING_COCKTAIL),

                // --- Редкие ---
                new Species("shadow_bat", "Сумеречный Нетопырь", Rarity.RARE, "Коллекционирует чужие тайны",
                        "pets/shadow_bat.jpg",
                        List.of("Скрытный", "Тщеславный", "Ночной", "Злопамятный"),
                        45, 11, 3,
                        "Ваншот", "3% шанс мгновенно убить обычной атакой.",
                        Abilities.ULTRASOUND),

                new Species("mantis_monk", "Богомол-Монах", Rarity.RARE, "Медитирует в тишине",
                        "pets/mantis_monk.jpg",
                        List.of("Неторопливый", "Сосредоточенный", "Терпеливый", "Молчаливый"),
                        45, 10, 3,
                        "Стойка богомола", "20% шанс контратаковать на 50% атаки.",
                        Abilities.SLASH_SERIES),

                new Species("spiky_beast", "Клыкастик", Rarity.RARE, "Рычит во сне",
                        "pets/spiky_beast.jpg",
                        List.of("Злобный", "Голодный", "Нелюдимый", "Сонливый"),
                        55, 7, 5,
                        "Вампиризм", "30% шанс украсть 50% урона обычной атаки в HP.",
                        Abilities.SPIKY_HIDE),

                // --- Эпические ---
                new Species("star_jester", "Звёздный Шут", Rarity.EPIC, "Смеётся над королями",
                        "pets/star_jester.jpg",
                        List.of("Насмешливый", "Тщеславный", "Беспечный", "Забывчивый"),
                        50, 12, 5,
                        "Звёздная регенерация", "+5 HP в начале каждого хода.",
                        Abilities.STAR_DUST),

                new Species("horned_chancellor", "Рогатый Канцлер", Rarity.EPIC, "Взимает долги",
                        "pets/horned_chancellor.jpg",
                        List.of("Педантичный", "Злопамятный", "Терпеливый", "Скупой"),
                        60, 13, 6,
                        "Цепи долга", "20% шанс обычной атакой снизить атаку врага на 15%.",
                        Abilities.BLOOD_CONTRACT),

                // --- Легендарный ---
                new Species("city_master", "Хозяин города", Rarity.LEGENDARY, "Правит целым городом",
                        "pets/city_master.jpg",
                        List.of("Властный", "Вежливый", "Педантичный", "Высокомерный"),
                        70, 16, 9,
                        "Волшебная трость", "25% шанс оглушить врага обычной атакой.",
                        Abilities.CANE_STRIKE)
        );
    }

    public List<Species> getAllSpecies() {
        return allSpecies;
    }

    public Optional<Species> getById(String id) {
        return allSpecies.stream().filter(s -> s.getId().equals(id)).findFirst();
    }

    public int getTotalCount() {
        return allSpecies.size();
    }
}
