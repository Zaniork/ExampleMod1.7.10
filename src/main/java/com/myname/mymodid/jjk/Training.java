package com.myname.mymodid.jjk;

import net.minecraft.entity.player.EntityPlayer;

/**
 * Treinamento: sessoes curtas que exigem permanecer no lugar e nao tomar dano.
 * Cada tipo desenvolve um atributo que afeta o combate de verdade.
 */
public final class Training {

    public static final String[] NAMES = {"Treino Fisico", "Controle de Energia", "Treino de Tecnicas",
        "Treino de Combate", "Resistencia", "Percepcao"};

    public static final String[] DESCS = {"Aumenta velocidade e dano fisico.",
        "Aumenta a energia maxima e a eficiencia energetica.",
        "Aumenta o poder das tecnicas amaldicoadas.",
        "Aumenta o dano de combos e a janela de Black Flash.",
        "Reduz o dano recebido e o custo da exaustao.",
        "Aumenta o alcance e a chance de criticos."};

    private Training() {
    }

    public static int duration(int type) {
        return 300 + type * 60;
    }

    public static void start(EntityPlayer p, PlayerData d, int type) {
        if (type < 0 || type >= NAMES.length) return;
        if (d.trainingType >= 0) {
            d.tell("Voce ja esta treinando.");
            return;
        }
        if (d.restriction == Restriction.HEAVENLY && type == 1) {
            d.tell("Restricao Celestial: sem energia para controlar.");
            return;
        }
        d.trainingType = type;
        d.trainingTicks = 0;
        d.trainX = p.posX;
        d.trainY = p.posY;
        d.trainZ = p.posZ;
        d.tell("Iniciando " + NAMES[type] + ". Fique no lugar por " + (duration(type) / 20) + "s.");
        d.sync();
    }

    public static void tick(EntityPlayer p, PlayerData d) {
        if (d.trainingType < 0) return;
        d.trainingTicks++;
        if (p.getDistanceSq(d.trainX, d.trainY, d.trainZ) > 6.0D) {
            interrupt(p, d, "Voce se moveu demais.");
            return;
        }
        if (d.trainingTicks % 100 == 0) {
            d.addXp(8);
            JJKFx.server(p.worldObj, JJKFx.FX_HEAL, p.posX, p.posY + 1.0D, p.posZ, 0, 0, 4, "random.orb");
        }
        if (d.trainingTicks >= duration(d.trainingType)) {
            complete(p, d);
        }
    }

    public static void complete(EntityPlayer p, PlayerData d) {
        int type = d.trainingType;
        d.trainingType = -1;
        d.trainingTicks = 0;
        if (type < 0) return;
        switch (type) {
            case 0: d.tPhys++; break;
            case 1: d.tControl++; break;
            case 2: d.tControl++; d.blackFlashMastery = Math.min(90, d.blackFlashMastery + 2); break;
            case 3: d.tCombat++; break;
            case 4: d.tResist++; break;
            default: d.tPerc++; break;
        }
        d.addXp(40 + type * 10);
        d.recalcMax();
        d.energy = d.maxEnergy;
        d.tell("Treino concluido: " + NAMES[type] + ". Atributo aprimorado.");
        Missions.onTraining(p, d);
        JJKNetwork.toast(p, "TREINO CONCLUIDO: " + NAMES[type], 0xFF18FFFF);
        d.sync();
    }

    public static void interrupt(EntityPlayer p, PlayerData d, String reason) {
        if (d.trainingType < 0) return;
        int type = d.trainingType;
        d.trainingType = -1;
        d.trainingTicks = 0;
        d.tell("Treino interrompido: " + reason);
        JJKNetwork.toast(p, "TREINO INTERROMPIDO", 0xFFFF5252);
        d.sync();
        if (type >= 0) JJKFx.server(p.worldObj, JJKFx.FX_OVERLOAD, p.posX, p.posY + 1.0D, p.posZ, 0, 0, 10, "random.fizz");
    }

    /** Bônus de dano do treino de combate. */
    public static float combatBonus(PlayerData d) {
        return Math.min(0.35F, d.tCombat * 0.01F);
    }

    /** Redução de dano do treino de resistência. */
    public static float resistBonus(PlayerData d) {
        return Math.min(0.40F, d.tResist * 0.012F);
    }
}
