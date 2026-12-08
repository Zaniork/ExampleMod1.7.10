package com.myname.mymodid.jjk;

/**
 * Classificacao de feiticeiro jujutsu (Grau 4 -> Grau Especial).
 * A progressao e feita por experiencia (XP) acumulada em missoes, treinos e combates.
 */
public enum Grade {

    GRADE_4("Grau 4", 0, 0, 0xFF9E9E9E),
    GRADE_3("Grau 3", 300, 20, 0xFF8BC34A),
    GRADE_2("Grau 2", 900, 50, 0xFF29B6F6),
    GRADE_1("Grau 1", 2000, 90, 0xFF7E57C2),
    SEMI_SPECIAL("Semi-Grau Especial", 4000, 140, 0xFFFFB300),
    SPECIAL("Grau Especial", 7500, 220, 0xFFFF1744);

    public final String display;
    public final int xpRequired;
    public final int energyBonus;
    public final int color;

    private Grade(String display, int xpRequired, int energyBonus, int color) {
        this.display = display;
        this.xpRequired = xpRequired;
        this.energyBonus = energyBonus;
        this.color = color;
    }

    public Grade next() {
        int i = ordinal() + 1;
        return i < values().length ? values()[i] : this;
    }

    public static Grade byIndex(int i) {
        Grade[] v = values();
        return i >= 0 && i < v.length ? v[i] : GRADE_4;
    }

    public static Grade forXp(int xp) {
        Grade g = GRADE_4;
        for (int i = 0; i < values().length; i++) {
            if (xp >= values()[i].xpRequired) g = values()[i];
        }
        return g;
    }

    /** Multiplicador de poder usado por tecnicas e dominios. */
    public float power() {
        return 1.0F + ordinal() * 0.30F;
    }

    public float damageScale() {
        return 1.0F + ordinal() * 0.12F;
    }
}
