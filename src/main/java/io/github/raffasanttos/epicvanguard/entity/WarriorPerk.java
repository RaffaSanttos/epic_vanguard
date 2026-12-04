package io.github.raffasanttos.epicvanguard.entity;

import net.minecraft.network.chat.Component;

import javax.annotation.Nullable;
import java.util.List;
import java.util.Locale;

/**
 * Talentos: 10 por classe, 1 ponto cada, só para aquela classe. O guerreiro ganha 1 ponto a cada 2 níveis, então no
 * nível 20 os 10 pontos compram todos. Os efeitos ficam em
 * {@link io.github.raffasanttos.epicvanguard.entity.util.WarriorTalents}.
 *
 * <p>NÃO mude a ordem: cada grupo de 10 é uma classe (na ordem de {@code SPEC_*}) e a posição dentro do grupo é o bit
 * salvo no mundo ({@code ClassTalents}) e define o nível exigido ({@link #LEVELS}).</p>
 */
public enum WarriorPerk {
    // Berserker
    CRITICAL_HIT, BRUTAL_BLOW, MOMENTUM, BLOODTHIRST, FRENZY,
    EARLY_RAGE, BLOOD_RAGE, WHIRLING_BLOW, EXECUTIONER, HOT_BLOOD,
    // Guardião
    THICK_SKIN, PROVOKER, WALL, FIRM_FOOTING, THORNS,
    SHIELD_BASH, BODYGUARD, QUICK_ROAR, LAST_BASTION, SENTINEL,
    // Duelista
    PERFECT_DODGE, QUICK_HAND, RIPOSTE, REFLEXES, SHADOW_STEP,
    DISARM, DUEL, WEAK_SPOT, DEEP_CUT, BLADE_DANCE,
    // Arqueiro
    MARKSMANSHIP, SHARPSHOOTER, FULL_QUIVER, QUICK_ESCAPE, FROST_ARROW,
    PIERCING_ARROW, EAGLE_EYE, DOUBLE_SHOT, MARKED_TARGET, LONG_SHOT,
    // Porta-estandarte
    HIGH_BANNER, COMMANDING_VOICE, MARCH, LEARNING, HIGH_MORALE,
    COURAGE, INSPIRATION, RALLY_CALL, PLANTED_BANNER, LAST_STAND;

    public static final int PER_CLASS = 10;
    /** Níveis por ponto de talento. */
    public static final int LEVELS_PER_POINT = 2;
    private static final int[] LEVELS = {2, 2, 4, 4, 6, 8, 10, 12, 14, 16};

    public int getSpecialization() {
        return ordinal() / PER_CLASS + 1;
    }

    public int getRequiredLevel() {
        return LEVELS[ordinal() % PER_CLASS];
    }

    /** Bit deste talento na máscara da classe. */
    public int bit() {
        return 1 << (ordinal() % PER_CLASS);
    }

    private String key() {
        return "epicvanguard.perk." + name().toLowerCase(Locale.ROOT);
    }

    public Component getName() {
        return Component.translatable(key() + ".name");
    }

    public Component getDescription() {
        return Component.translatable(key() + ".desc");
    }

    /** Os 10 talentos da classe (lista vazia se não houver classe). */
    public static List<WarriorPerk> forSpec(int specialization) {
        if (specialization < 1 || specialization * PER_CLASS > values().length) return List.of();
        return List.of(values()).subList((specialization - 1) * PER_CLASS, specialization * PER_CLASS);
    }

    @Nullable
    public static WarriorPerk byOrdinal(int ordinal) {
        WarriorPerk[] values = values();
        return ordinal >= 0 && ordinal < values.length ? values[ordinal] : null;
    }

    /** Pontos totais ganhos até este nível. */
    public static int pointsForLevel(int level) {
        return Math.max(0, level / LEVELS_PER_POINT);
    }

    /** Descarta bits desconhecidos (ex.: de uma versão futura). */
    public static int sanitize(int mask) {
        return mask & ((1 << PER_CLASS) - 1);
    }

    /**
     * Saves antigos ({@code Perks}): os talentos de classe viram o equivalente de hoje. Os gerais agora são habilidades
     * automáticas, então os pontos gastos neles voltam.
     */
    public static int fromLegacy(int mask, int specialization) {
        WarriorPerk first, second;
        switch (specialization) {
            case WarriorCompanionEntity.SPEC_BERSERKER -> { first = BLOODTHIRST; second = FRENZY; }
            case WarriorCompanionEntity.SPEC_GUARDIAN -> { first = WALL; second = QUICK_ROAR; }
            case WarriorCompanionEntity.SPEC_DUELIST -> { first = RIPOSTE; second = SHADOW_STEP; }
            case WarriorCompanionEntity.SPEC_ARCHER -> { first = PIERCING_ARROW; second = DOUBLE_SHOT; }
            case WarriorCompanionEntity.SPEC_STANDARD_BEARER -> { first = HIGH_BANNER; second = MARCH; }
            default -> { return 0; }
        }
        int data = 0;
        if ((mask & (1 << 6)) != 0) data |= first.bit();
        if ((mask & (1 << 7)) != 0) data |= second.bit();
        if ((mask & (1 << 3)) != 0 && specialization == WarriorCompanionEntity.SPEC_ARCHER) data |= SHARPSHOOTER.bit();
        return data;
    }
}
