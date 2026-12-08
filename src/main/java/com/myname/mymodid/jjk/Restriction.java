package com.myname.mymodid.jjk;

/**
 * Condicoes especiais de nascimento. A Restricao Celestial zera a energia
 * amaldicoada em troca de forca fisica absurda (Toji / Maki).
 */
public enum Restriction {

    NONE("Nenhuma", "Sem restricao celestial.", 1.0F, 0.0F, 0.0F, 1.0F, 1.0F),
    HEAVENLY("Restricao Celestial",
            "Zero energia amaldicoada. +60% dano corpo a corpo, +25% velocidade e +4 de vida maxima.",
            0.0F, 0.60F, 0.25F, 1.25F, 1.0F),
    VOW("Voto Vinculante",
            "Troca 40% da energia maxima por +35% de dano e +10% de velocidade.",
            0.6F, 0.35F, 0.10F, 1.0F, 1.0F);

    public final String display;
    public final String desc;
    public final float energyMultiplier;
    public final float damageBonus;
    public final float speedBonus;
    public final float healthMultiplier;
    public final float perception;

    private Restriction(String display, String desc, float energyMultiplier, float damageBonus, float speedBonus,
            float healthMultiplier, float perception) {
        this.display = display;
        this.desc = desc;
        this.energyMultiplier = energyMultiplier;
        this.damageBonus = damageBonus;
        this.speedBonus = speedBonus;
        this.healthMultiplier = healthMultiplier;
        this.perception = perception;
    }

    public static Restriction byName(String name) {
        for (int i = 0; i < values().length; i++) {
            if (values()[i].name().equals(name)) return values()[i];
        }
        return NONE;
    }
}
