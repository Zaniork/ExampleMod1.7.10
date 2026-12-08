package com.myname.mymodid.jjk;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.DamageSource;

/**
 * Regras de energia amaldicoada: regeneracao natural, eficiencia, sobrecarga
 * (usar uma tecnica sem energia causa dano de retorno) e exaustao.
 */
public final class CursedEnergy {

    private CursedEnergy() {
    }

    public static void tick(EntityPlayer p, PlayerData d) {
        if (p.worldObj.isRemote) return;

        for (int i = 0; i < d.cooldowns.length; i++) {
            if (d.cooldowns[i] > 0) d.cooldowns[i]--;
        }
        if (d.domainCooldown > 0) d.domainCooldown--;
        if (d.dodgeCooldown > 0) d.dodgeCooldown--;
        if (d.blindfoldCooldown > 0) d.blindfoldCooldown--;
        if (d.exhaustion > 0) d.exhaustion--;
        if (d.overload > 0) d.overload--;
        if (d.heavyWindow > 0) d.heavyWindow--;
        if (d.comboTicks > 0) {
            d.comboTicks--;
            if (d.comboTicks == 0) d.combo = 0;
        }

        if (p.ticksExisted % 20 == 0) d.applyAttributes();

        boolean canRegen = d.restriction != Restriction.HEAVENLY && d.exhaustion <= 0;
        if (canRegen && p.ticksExisted % 10 == 0) {
            int amount = 1 + d.tControl / 8;
            if (d.clan == Clan.GOJO) amount++;
            if (d.clan == Clan.OKKOTSU) amount++;
            if (p.isPotionActive(net.minecraft.potion.Potion.regeneration)) amount += 2;
            d.energy = Math.min(d.maxEnergy, d.energy + amount);
        }

        if (d.exhaustion > 0 && p.ticksExisted % 40 == 0 && d.energy > 0) {
            d.energy = Math.max(0, d.energy - 1);
        }

        if (d.domainTicks > 0) {
            d.domainTicks--;
            if (d.domainTicks == 0) Domains.stop(p, d);
        }
    }

    /** Custo efetivo da tecnica (treino de controle reduz o desperdicio). */
    public static int cost(PlayerData d, int base) {
        float reduction = Math.min(0.35F, d.tControl * 0.006F);
        if (d.clan == Clan.GOJO) reduction += 0.10F;
        if (d.trainingType == 1) reduction += 0.10F;
        int c = (int) Math.ceil(base * (1.0F - reduction));
        return Math.max(1, c);
    }

    public static boolean spend(EntityPlayer p, PlayerData d, int cost) {
        if (p.worldObj.isRemote) return false;
        if (d.restriction == Restriction.HEAVENLY) {
            d.tell("Voce nao possui energia amaldicoada.");
            return false;
        }
        if (d.exhaustion > 0) {
            d.tell("Seu fluxo de energia esta exausto (" + (d.exhaustion / 20 + 1) + "s).");
            return false;
        }
        if (d.energy < cost) {
            overload(p, d);
            return false;
        }
        d.energy -= cost;
        return true;
    }

    /** Sobrecarga: tentar usar energia que nao existe queima o corpo. */
    public static void overload(EntityPlayer p, PlayerData d) {
        d.overload = 60;
        d.exhaustion = 60;
        d.energy = 0;
        p.attackEntityFrom(DamageSource.magic, 2.0F);
        d.tell("Sobrecarga amaldicoada! Energia insuficiente.");
        JJKFx.server(p.worldObj, JJKFx.FX_OVERLOAD, p.posX, p.posY + 1.0D, p.posZ, 0, 0, 20, "random.fizz");
        d.sync();
    }

    public static int regenPerSecond(PlayerData d) {
        if (d.restriction == Restriction.HEAVENLY || d.exhaustion > 0) return 0;
        int amount = 2 + d.tControl / 4;
        if (d.clan == Clan.GOJO || d.clan == Clan.OKKOTSU) amount++;
        return amount;
    }
}
