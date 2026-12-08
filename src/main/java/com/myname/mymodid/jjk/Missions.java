package com.myname.mymodid.jjk;

import java.util.Random;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;

import com.myname.mymodid.jjk.JJKItems;

/**
 * Missoes jujutsu: exterminio, investigacao, defesa, coleta, treino, duelo,
 * chefe e grau especial. O progresso e sempre contado no servidor.
 */
public final class Missions {

    public static final int T_EXTERMINIO = 0;
    public static final int T_ELITE = 1;
    public static final int T_INVESTIGACAO = 2;
    public static final int T_DEFESA = 3;
    public static final int T_COLETA = 4;
    public static final int T_TREINO = 5;
    public static final int T_DUELO = 6;
    public static final int T_CHEFE = 7;
    public static final int T_ESPECIAL = 8;
    public static final int T_EMERGENCIA = 9;

    public static final String[] NAMES = {"Exterminio de Maldicoes", "Caca de Elite", "Investigacao Amaldicoada",
        "Defesa de Civis", "Coleta de Fragmentos", "Treinamento Supervisionado", "Duelo de Feiticeiros",
        "Exorcismo de Chefe", "Missao de Grau Especial", "Evento de Emergencia"};

    public static final String[] DESCS = {"Extermine 5 maldicoes de qualquer grau.",
        "Extermine 2 maldicoes de grau 2 ou superior.", "Investigue e extermine 3 maldicoes.",
        "Sobreviva 2 minutos sem morrer.", "Colete 3 fragmentos de energia amaldicoada.",
        "Conclua 2 sessoes de treinamento.", "Derrote um feiticeiro hostil.",
        "Derrote uma maldicao de grau especial.", "Extermine 6 maldicoes de grau 2 ou superior.",
        "Sobreviva 90 segundos e derrote uma maldicao de elite."};

    private static final Random RAND = new Random();

    private Missions() {
    }

    public static String describe(int type) {
        if (type < 0 || type >= DESCS.length) return "Nenhuma missao ativa.";
        return DESCS[type];
    }

    public static String name(int type) {
        if (type < 0 || type >= NAMES.length) return "Nenhuma";
        return NAMES[type];
    }

    public static void randomStart(EntityPlayer p, PlayerData d) {
        if (d.missionType >= 0) {
            d.tell("Voce ja tem uma missao ativa: " + name(d.missionType));
            return;
        }
        int type = RAND.nextInt(NAMES.length - 1);
        // Missoes perigosas exigem graduacao maior.
        int max = 2;
        if (d.grade.ordinal() >= Grade.GRADE_2.ordinal()) max = 5;
        if (d.grade.ordinal() >= Grade.GRADE_1.ordinal()) max = 7;
        if (d.grade.ordinal() >= Grade.SPECIAL.ordinal()) max = 9;
        if (type > max) type = RAND.nextInt(max + 1);
        start(p, d, type);
    }

    public static void start(EntityPlayer p, PlayerData d, int type) {
        if (type < 0 || type >= NAMES.length) return;
        if (d.missionType >= 0) {
            d.tell("Conclua ou abandone a missao atual primeiro.");
            return;
        }
        d.missionType = type;
        d.missionProgress = 0;
        d.missionTarget = targetFor(type);
        d.missionReward = rewardFor(type, d.grade);
        d.tell("Nova missao: " + name(type) + " (" + d.missionTarget + ")");
        d.tell(describe(type));
        d.sync();
    }

    public static int targetFor(int type) {
        switch (type) {
            case T_EXTERMINIO: return 5;
            case T_ELITE: return 2;
            case T_INVESTIGACAO: return 3;
            case T_DEFESA: return 120;
            case T_COLETA: return 3;
            case T_TREINO: return 2;
            case T_DUELO: return 1;
            case T_CHEFE: return 1;
            case T_ESPECIAL: return 6;
            case T_EMERGENCIA: return 2;
            default: return 1;
        }
    }

    public static int rewardFor(int type, Grade g) {
        int base = 60 + type * 25;
        return base + g.ordinal() * 30;
    }

    public static void progress(EntityPlayer p, PlayerData d, int type, int amount) {
        if (d.missionType != type) return;
        d.missionProgress += amount;
        if (d.missionProgress >= d.missionTarget) {
            complete(p, d);
        } else {
            d.tell("Missao: " + d.missionProgress + "/" + d.missionTarget);
            d.sync();
        }
    }

    public static void complete(EntityPlayer p, PlayerData d) {
        int reward = d.missionReward;
        String name = name(d.missionType);
        d.missionType = -1;
        d.missionProgress = 0;
        d.missionTarget = 0;
        d.missionsDone++;
        d.addXp(reward);
        d.bonusEnergy += 5;
        d.recalcMax();
        d.energy = d.maxEnergy;
        if (JJKItems.shard != null) {
            ItemStack st = new ItemStack(JJKItems.shard, 1 + RAND.nextInt(3));
            if (!p.inventory.addItemStackToInventory(st)) p.dropPlayerItemWithRandomChoice(st, false);
        }
        d.tell("Missao concluida: " + name + " (+" + reward + " XP, +5 energia maxima)");
        JJKNetwork.toast(p, "MISSAO CONCLUIDA: " + name, 0xFF69F0AE);
        JJKFx.server(p.worldObj, JJKFx.FX_GRADE_UP, p.posX, p.posY + 1.0D, p.posZ, 0, 0, 20, "random.levelup");
        d.sync();
    }

    public static void abandon(EntityPlayer p, PlayerData d) {
        if (d.missionType < 0) {
            d.tell("Nenhuma missao ativa.");
            return;
        }
        d.tell("Missao abandonada: " + name(d.missionType));
        d.missionType = -1;
        d.missionProgress = 0;
        d.missionTarget = 0;
        d.sync();
    }

    public static void onCurseKill(EntityPlayer p, PlayerData d, int tier) {
        d.curseKills++;
        if (d.missionType == T_EXTERMINIO) progress(p, d, T_EXTERMINIO, 1);
        else if (d.missionType == T_INVESTIGACAO) progress(p, d, T_INVESTIGACAO, 1);
        else if (d.missionType == T_ELITE && tier >= 2) progress(p, d, T_ELITE, 1);
        else if (d.missionType == T_ESPECIAL && tier >= 2) progress(p, d, T_ESPECIAL, 1);
        else if (d.missionType == T_EMERGENCIA && tier >= 3) progress(p, d, T_EMERGENCIA, 1);
    }

    public static void onBossKill(EntityPlayer p, PlayerData d) {
        if (d.missionType == T_CHEFE) progress(p, d, T_CHEFE, 1);
        else if (d.missionType == T_EMERGENCIA) progress(p, d, T_EMERGENCIA, 1);
    }

    public static void onPlayerKill(EntityPlayer p, PlayerData d) {
        d.playerKills++;
        if (d.missionType == T_DUELO) progress(p, d, T_DUELO, 1);
    }

    public static void onShard(EntityPlayer p, PlayerData d) {
        if (d.missionType == T_COLETA) progress(p, d, T_COLETA, 1);
    }

    public static void onTraining(EntityPlayer p, PlayerData d) {
        if (d.missionType == T_TREINO) progress(p, d, T_TREINO, 1);
    }

    public static void tick(EntityPlayer p, PlayerData d) {
        if (d.missionType == T_DEFESA || d.missionType == T_EMERGENCIA) {
            if (p.ticksExisted % 20 == 0) {
                d.missionProgress++;
                if (d.missionProgress >= d.missionTarget) {
                    if (d.missionType == T_DEFESA) complete(p, d);
                    else {
                        d.tell("Tempo de emergencia cumprido. Extermine a elite.");
                        d.missionType = T_ELITE;
                        d.missionProgress = 0;
                        d.missionTarget = 1;
                        d.missionReward += 40;
                        d.sync();
                    }
                }
            }
        }
    }
}
