package com.myname.mymodid.jjk;

/**
 * Linhagens jujutsu. Cada cla concede um bonus passivo e uma tecnica inata
 * (desbloqueada automaticamente ao entrar no cla).
 */
public enum Clan {

    NONE("Sem Linhagem", "Nenhum traco hereditario.", 0, 0.0F, 0, ""),
    GOJO("Gojo", "Limitless: +30 energia e +15% de eficiencia energetica.", 30, 0.05F, 0, "limitless_blue"),
    ZENIN("Zenin", "Dez Sombras: +20 energia e +10% de dano.", 20, 0.10F, 0, "divine_dogs"),
    KAMO("Kamo", "Manipulacao de Sangue: +10% de dano e cura ao acertar com sangue.", 20, 0.10F, 0, "blood_piercing"),
    INUMAKI("Inumaki", "Fala Amaldicoada: +20 energia e controle aprimorado.", 20, 0.0F, 0, "cursed_speech"),
    KUGISAKI("Kugisaki", "Boneca de Palha: +8% de dano e +5% de critico.", 10, 0.08F, 5, "straw_doll"),
    GETO("Geto", "Manipulacao de Maldicoes: +25 energia, invocacoes mais fortes.", 25, 0.05F, 0, "curse_manipulation"),
    ITADORI("Itadori", "Recipiente: +15% de dano fisico e +4 de vida.", 15, 0.15F, 0, "divergent_fist"),
    FUSHIGURO("Fushiguro", "Dez Sombras: +15 energia e invocacoes mais baratas.", 15, 0.05F, 0, "nue"),
    OKKOTSU("Okkotsu", "Energia Amaldicoada Monstruosa: +40 energia.", 40, 0.05F, 0, "reverse_self");

    public final String display;
    public final String desc;
    public final int energyBonus;
    public final float damageBonus;
    public final int critBonus;
    public final String innate;

    private Clan(String display, String desc, int energyBonus, float damageBonus, int critBonus, String innate) {
        this.display = display;
        this.desc = desc;
        this.energyBonus = energyBonus;
        this.damageBonus = damageBonus;
        this.critBonus = critBonus;
        this.innate = innate;
    }

    public static Clan byName(String name) {
        for (int i = 0; i < values().length; i++) {
            if (values()[i].name().equals(name)) return values()[i];
        }
        return NONE;
    }
}
