package com.myname.mymodid.jjk;

import net.minecraft.entity.player.EntityPlayer;

/**
 * Configuracao do mod. Ajusta sistemas que podem consumir mais recursos.
 */
public final class JJKConfig {

    public static boolean worldEvents = true;
    public static int eventInterval = 1400;
    public static boolean naturalSpawns = true;
    public static int maxPerEvent = 4;
    public static boolean hostileSorcerers = true;

    private JJKConfig() {
    }

    public static void apply() {
        worldEvents = WorldEvents.worldEvents;
        eventInterval = WorldEvents.eventInterval;
        naturalSpawns = WorldEvents.naturalSpawns;
        maxPerEvent = WorldEvents.maxPerEvent;
        hostileSorcerers = WorldEvents.hostileSorcerers;
    }

    public static boolean showHud(EntityPlayer p) {
        return p != null;
    }
}
