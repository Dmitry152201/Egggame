package com.egggame.battle;

import java.util.List;

/**
 * Составная активная способность: набор эффектов плюс отображаемые
 * название и описание.
 */
public class CompositeAbility implements ActiveAbility {

    private final String id;
    private final String name;
    private final String description;
    private final List<AbilityEffect> effects;

    public CompositeAbility(String id, String name, String description, List<AbilityEffect> effects) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.effects = List.copyOf(effects);
    }

    @Override
    public String id() {
        return id;
    }

    @Override
    public String name() {
        return name;
    }

    @Override
    public String description() {
        return description;
    }

    @Override
    public void use(BattleContext ctx, Combatant user, Combatant target) {
        for (AbilityEffect effect : effects) {
            effect.apply(ctx, user, target);
        }
    }
}
