package io.github.raffasanttos.epicvanguard.entity;

/**
 * Habilidades: a progressão comum. Todo companheiro, de qualquer classe, libera cada uma sozinho ao chegar no nível.
 * O que é próprio da classe fica nos talentos ({@link WarriorPerk}).
 */
public enum WarriorSkill {
    RATIONS("rations", 1),
    VITALITY("vitality", 2),
    POTIONS("potions", 3),
    IRON_SKIN("iron_skin", 4),
    WARCRY("warcry", 5),
    CAREFUL_GEAR("careful_gear", 6),
    SWIFT_FEET("swift_feet", 8),
    FIELD_MEDIC("field_medic", 10),
    SECOND_WIND("second_wind", 15),
    LEGEND("legend", 20);

    private final String id;
    private final int level;

    WarriorSkill(String id, int level) {
        this.id = id;
        this.level = level;
    }

    public int getLevel() { return level; }

    /** Base das chaves de texto: {@code .name}, {@code .short} e {@code .desc}. */
    public String key() { return "epicvanguard.skill." + id; }
}
