package com.myname.mymodid.jjk;

import java.io.File;
import java.util.List;

import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.ChatComponentText;
import net.minecraft.world.World;

import net.minecraftforge.common.config.Configuration;

import com.myname.mymodid.jjk.entity.EntityCurse;

/**
 * Eventos do mundo: surtos de maldicoes, invasao de chefe e feiticeiros hostis.
 * Nao dependem da acao do jogador; rodam no servidor em intervalo configuravel.
 */
public final class WorldEvents {

    public static Configuration CONFIG;
    public static boolean worldEvents = true;
    public static int eventInterval = 1400;
    public static boolean naturalSpawns = true;
    public static int maxPerEvent = 4;
    public static boolean hostileSorcerers = true;

    private static int ticks;

    private WorldEvents() {
    }

    public static void load(File file) {
        CONFIG = new Configuration(file);
        CONFIG.load();
        worldEvents = CONFIG.get(Configuration.CATEGORY_GENERAL, "worldEvents", true,
                "Ativa eventos dinamicos de maldicoes no mundo.").getBoolean(true);
        eventInterval = CONFIG.get(Configuration.CATEGORY_GENERAL, "eventInterval", 1400,
                "Ticks entre eventos do mundo (20 ticks = 1 segundo).").getInt(1400);
        naturalSpawns = CONFIG.get(Configuration.CATEGORY_GENERAL, "naturalSpawns", true,
                "Permite spawn natural de maldicoes em biomas.").getBoolean(true);
        maxPerEvent = CONFIG.get(Configuration.CATEGORY_GENERAL, "maxCursesPerEvent", 4,
                "Maximo de maldicoes por evento.").getInt(4);
        hostileSorcerers = CONFIG.get(Configuration.CATEGORY_GENERAL, "hostileSorcerers", true,
                "Permite o aparecimento de feiticeiros hostis nos eventos.").getBoolean(true);
        if (CONFIG.hasChanged()) CONFIG.save();
    }

    public static void tick(MinecraftServer srv) {
        if (!worldEvents || srv == null) return;
        ticks++;
        int interval = Math.max(200, eventInterval);
        if (ticks % interval != 0) return;

        List<?> players = srv.getConfigurationManager().playerEntityList;
        if (players.isEmpty()) return;
        EntityPlayerMP p = (EntityPlayerMP) players.get(srv.getEntityWorld().rand.nextInt(players.size()));
        if (p == null || p.worldObj == null) return;
        World w = p.worldObj;
        PlayerData d = PlayerData.get(p);
        int grade = d == null ? 0 : d.grade.ordinal();

        int roll = w.rand.nextInt(100);
        if (roll < 72) {
            cursePack(p, w, grade);
        } else if (roll < 90 && hostileSorcerers) {
            sorcerer(p, w, grade);
        } else {
            boss(p, w);
        }
    }

    private static void cursePack(EntityPlayerMP p, World w, int grade) {
        int tier = grade >= 3 ? 2 : (grade >= 2 ? 1 : 0);
        int count = 1 + w.rand.nextInt(Math.max(1, Math.min(maxPerEvent, 2 + grade)));
        for (int i = 0; i < count; i++) {
            double a = w.rand.nextDouble() * Math.PI * 2.0D;
            double r = 10.0D + w.rand.nextDouble() * 8.0D;
            JJKEntities.spawn(w, p.posX + Math.cos(a) * r, p.posY + 1.0D, p.posZ + Math.sin(a) * r, tier, false, "");
        }
        JJKFx.server(w, JJKFx.FX_INVASION, p.posX, p.posY + 1.0D, p.posZ, 0, 0, 30, "mob.wither.idle");
        p.addChatMessage(new ChatComponentText("[JJK] Uma concentracao de energia amaldicoada surgiu perto de voce."));
    }

    private static void sorcerer(EntityPlayerMP p, World w, int grade) {
        double a = w.rand.nextDouble() * Math.PI * 2.0D;
        double r = 14.0D + w.rand.nextDouble() * 6.0D;
        JJKEntities.spawnSorcerer(w, p.posX + Math.cos(a) * r, p.posY + 1.0D, p.posZ + Math.sin(a) * r,
                Math.min(5, grade + 1), false, "");
        JJKFx.server(w, JJKFx.FX_SWAP, p.posX + Math.cos(a) * r, p.posY + 1.0D, p.posZ + Math.sin(a) * r, 0, 0, 24,
                "mob.endermen.portal");
        p.addChatMessage(new ChatComponentText("[JJK] Um feiticeiro hostil apareceu na regiao."));
    }

    private static void boss(EntityPlayerMP p, World w) {
        double a = w.rand.nextDouble() * Math.PI * 2.0D;
        EntityCurse boss = JJKEntities.spawn(w, p.posX + Math.cos(a) * 18.0D, p.posY + 1.0D,
                p.posZ + Math.sin(a) * 18.0D, 4, false, "");
        if (boss != null) boss.setCustomNameTag("Maldicao Especial: Invasora");
        JJKFx.server(w, JJKFx.FX_DOMAIN_START, p.posX, p.posY + 1.0D, p.posZ, 12.0D, 0, 0, "mob.wither.spawn");
        p.addChatMessage(new ChatComponentText(
                "[JJK] ALERTA: uma maldicao de grau especial apareceu. Sobreviva ou exorcize-a."));
        JJKNetwork.toast(p, "MALDICAO DE GRAU ESPECIAL", 0xFFFF1744);
    }

    public static void reset() {
        ticks = 0;
    }
}
