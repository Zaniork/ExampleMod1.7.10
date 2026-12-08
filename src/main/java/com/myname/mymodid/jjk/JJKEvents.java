package com.myname.mymodid.jjk;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.server.MinecraftServer;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.PlayerEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.player.EntityItemPickupEvent;
import net.minecraftforge.event.world.WorldEvent;

/**
 * Ponte entre o Minecraft e os sistemas do mod. Nada de logica pesada aqui:
 * os sistemas cuidam das regras e o servidor valida tudo.
 */
public class JJKEvents {

    @SubscribeEvent
    public void respawn(PlayerEvent.PlayerRespawnEvent event) {
        if (event.player == null) return;
        PlayerData d = PlayerData.get(event.player);
        if (d == null) return;
        d.resetAttributes();
        d.recalcMax();
        d.applyAttributes();
        d.sync();
    }

    @SubscribeEvent
    public void loggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        EntityPlayer p = event.player;
        PlayerData d = PlayerData.get(p);
        if (d == null) return;
        d.resetAttributes();
        d.recalcMax();
        d.applyAttributes();
        if (d.clan == Clan.NONE) {
            d.tell("Bem-vindo ao mundo jujutsu. Use /jjk status e escolha um cla com /jjk clan <nome>.");
            d.tell("Teclas: J menu, K tecnica, G dominio, R golpe pesado, V esquiva, H trocar tecnica.");
        }
        d.sync();
        JJKFx.server(p.worldObj, JJKFx.FX_GRADE_UP, p.posX, p.posY + 1.0D, p.posZ, 0, 0, 10, "random.orb");
    }

    @SubscribeEvent
    public void loggedOut(PlayerEvent.PlayerLoggedOutEvent event) {
        if (event.player == null) return;
        PlayerData d = PlayerData.get(event.player);
        Domains.stop(event.player, d);
        if (d != null) {
            d.trainingType = -1;
            d.sync();
            d.detach();
        }
    }

    @SubscribeEvent
    public void playerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        EntityPlayer p = event.player;
        if (p == null || p.worldObj == null || p.worldObj.isRemote) return;
        PlayerData d = PlayerData.get(p);
        if (d == null) return;

        CursedEnergy.tick(p, d);
        Training.tick(p, d);
        Missions.tick(p, d);

        if (p.ticksExisted % 10 == 0) d.sync();
    }

    @SubscribeEvent
    public void hurt(LivingHurtEvent event) {
        CombatSystem.onHurt(event);
    }

    @SubscribeEvent
    public void death(LivingDeathEvent event) {
        CombatSystem.onDeath(event);
    }

    @SubscribeEvent
    public void pickup(EntityItemPickupEvent event) {
        if (event.entityPlayer == null || event.item == null) return;
        ItemStack st = event.item.getEntityItem();
        if (st == null || st.getItem() != JJKItems.shard) return;
        PlayerData d = PlayerData.get(event.entityPlayer);
        if (d == null) return;
        Missions.onShard(event.entityPlayer, d);
        d.sync();
    }

    @SubscribeEvent
    public void serverTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        Runnable r;
        while ((r = com.myname.mymodid.JujutsuKaisenMod.SERVER_TASKS.poll()) != null) {
            try {
                r.run();
            } catch (Throwable t) {
                t.printStackTrace();
            }
        }
        MinecraftServer srv = MinecraftServer.getServer();
        if (srv == null) return;
        Domains.tick(srv);
        WorldEvents.tick(srv);
    }

    @SubscribeEvent
    public void worldUnload(WorldEvent.Unload event) {
        // Garante que dominios de um mundo descarregado nao fiquem orfaos.
        if (event.world != null && !event.world.isRemote && event.world.provider.dimensionId == 0) {
            Domains.clearAll();
        }
    }
}
