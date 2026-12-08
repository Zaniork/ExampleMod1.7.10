package com.myname.mymodid.jjk;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.DamageSource;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;

import com.myname.mymodid.jjk.entity.EntityCurse;
import com.myname.mymodid.jjk.entity.EntitySorcerer;

/**
 * Combate: combos, ataques pesados, janela de Black Flash, esquiva, contra-ataque,
 * escudo de energia e recompensas por abate. Toda a logica roda no servidor.
 */
public final class CombatSystem {

    private CombatSystem() {
    }

    public static void heavyPrepare(EntityPlayer p, PlayerData d) {
        if (p.worldObj.isRemote) return;
        if (d.heavyWindow > 0) {
            d.tell("Ja esta concentrando o golpe.");
            return;
        }
        if (d.restriction != Restriction.HEAVENLY) {
            int cost = CursedEnergy.cost(d, 8);
            if (!CursedEnergy.spend(p, d, cost)) return;
        }
        d.heavyWindow = 18;
        p.addChatMessage(new ChatComponentText("[JJK] Golpe pesado preparado! Acerte em ate 0.9s para Black Flash."));
        JJKFx.server(p.worldObj, JJKFx.FX_RATIO, p.posX, p.posY + 1.2D, p.posZ, 0, 0, 10, "random.orb");
        d.sync();
    }

    public static void dodge(EntityPlayer p, PlayerData d) {
        if (p.worldObj.isRemote) return;
        if (d.dodgeCooldown > 0) {
            d.tell("Esquiva em recarga (" + (d.dodgeCooldown / 20 + 1) + "s).");
            return;
        }
        if (d.restriction != Restriction.HEAVENLY) {
            if (!CursedEnergy.spend(p, d, CursedEnergy.cost(d, 10))) return;
        }
        double dx = p.motionX;
        double dz = p.motionZ;
        if (dx * dx + dz * dz < 0.001D) {
            dx = -net.minecraft.util.MathHelper.sin(p.rotationYaw * (float) Math.PI / 180.0F);
            dz = net.minecraft.util.MathHelper.cos(p.rotationYaw * (float) Math.PI / 180.0F) * -1.0F;
        }
        double len = Math.sqrt(dx * dx + dz * dz);
        if (len < 0.01D) len = 0.01D;
        p.motionX = dx / len * 1.1D;
        p.motionZ = dz / len * 1.1D;
        p.velocityChanged = true;
        p.hurtResistantTime = 14;
        d.dodgeCooldown = 45;
        JJKFx.server(p.worldObj, JJKFx.FX_DODGE, p.posX, p.posY + 0.7D, p.posZ, 0, 0, 12, "mob.endermen.portal");
        d.sync();
    }

    public static void onHurt(LivingHurtEvent event) {
        if (event.entityLiving == null || event.entityLiving.worldObj == null
                || event.entityLiving.worldObj.isRemote) {
            return;
        }
        EntityLivingBase victim = event.entityLiving;
        Entity src = event.source.getEntity();

        if (src instanceof EntityPlayer) {
            EntityPlayer p = (EntityPlayer) src;
            PlayerData d = PlayerData.get(p);
            if (d != null && victim != p) {
                float mult = d.grade.damageScale();
                mult += d.clan.damageBonus;
                mult += d.restriction.damageBonus;
                mult += Training.combatBonus(d);
                mult += Math.min(0.20F, d.combo * 0.02F);
                if (d.overload > 0) mult *= 0.75F;
                if (p.getHeldItem() != null && p.getHeldItem().getItem() instanceof JJKItems.ItemCursedSword) {
                    mult += 0.15F;
                }
                if (d.heavyWindow > 0) {
                    mult += 0.35F;
                    int chance = d.blackFlashMastery;
                    if (p.worldObj.rand.nextInt(100) < chance) {
                        blackFlash(p, d, victim);
                        mult += 1.5F;
                    }
                    d.heavyWindow = 0;
                }
                event.ammount = event.ammount * mult;
                d.combo++;
                d.comboTicks = 40;
            }
        }

        if (victim instanceof EntityPlayer) {
            EntityPlayer p = (EntityPlayer) victim;
            PlayerData d = PlayerData.get(p);
            if (d != null) {
                if (d.trainingType >= 0) Training.interrupt(p, d, "voce foi atacado.");
                if (d.restriction != Restriction.HEAVENLY && d.energy >= 10 && event.ammount > 0.5F) {
                    d.energy -= 10;
                    float reduce = 0.15F + Training.resistBonus(d) + Math.min(0.10F, d.tControl * 0.002F);
                    event.ammount = event.ammount * (1.0F - Math.min(0.50F, reduce));
                    JJKFx.server(p.worldObj, JJKFx.FX_SHIELD, p.posX, p.posY + 1.0D, p.posZ, 0, 0, 6,
                            "random.orb");
                }
                if (p.isBlocking() && src instanceof EntityLivingBase && !(src instanceof EntityPlayer)) {
                    ((EntityLivingBase) src).attackEntityFrom(DamageSource.causePlayerDamage(p),
                            event.ammount * 0.25F);
                    ((EntityLivingBase) src).addPotionEffect(new PotionEffect(Potion.moveSlowdown.id, 30, 1));
                }
                if (d.domainTicks > 0 && Domains.find(p) == null) {
                    d.domainTicks = 0;
                    d.activeDomain = "";
                }
                d.sync();
            }
        }
    }

    public static void blackFlash(EntityPlayer p, PlayerData d, EntityLivingBase target) {
        d.blackFlashCount++;
        d.blackFlashMastery = Math.min(90, d.blackFlashMastery + 3);
        d.addXp(40);
        p.addChatMessage(new ChatComponentText("[JJK] BLACK FLASH! Dano espacial amortecido por 0.000001s."));
        JJKNetwork.toast(p, "BLACK FLASH", 0xFFFF1744);
        JJKNetwork.flash(p);
        JJKFx.server(p.worldObj, JJKFx.FX_BLACK_FLASH, target.posX, target.posY + target.height * 0.6D, target.posZ,
                0, 0, 40, "random.explode");
        if (d.blackFlashCount % 5 == 0) {
            d.tell("Seu dominio de Black Flash aumentou: " + d.blackFlashMastery + "%");
        }
        d.sync();
    }

    public static void onDeath(LivingDeathEvent event) {
        if (event.entityLiving == null || event.entityLiving.worldObj == null
                || event.entityLiving.worldObj.isRemote) {
            return;
        }
        EntityLivingBase victim = event.entityLiving;
        Entity src = event.source.getEntity();

        if (victim instanceof EntityPlayer) {
            PlayerData vd = PlayerData.get((EntityPlayer) victim);
            if (vd != null) {
                Domains.stop((EntityPlayer) victim, vd);
                vd.combo = 0;
                vd.trainingType = -1;
            }
        }

        if (!(src instanceof EntityPlayer)) return;
        EntityPlayer killer = (EntityPlayer) src;
        PlayerData d = PlayerData.get(killer);
        if (d == null) return;

        if (victim instanceof EntityCurse) {
            EntityCurse curse = (EntityCurse) victim;
            int tier = curse.getTier();
            d.addXp(20 + tier * 25);
            Missions.onCurseKill(killer, d, tier);
            if (tier >= 4) {
                d.addXp(150);
                Missions.onBossKill(killer, d);
                killer.addChatMessage(new ChatComponentText("[JJK] Maldicao de grau especial exorcizada!"));
                JJKNetwork.toast(killer, "CHEFE EXORCIZADO", 0xFFFFB300);
            }
            d.sync();
        } else if (victim instanceof EntitySorcerer) {
            d.addXp(80);
            Missions.onPlayerKill(killer, d);
            d.sync();
        }
    }
}
