package com.myname.mymodid.jjk;

import java.util.Random;

import net.minecraft.world.World;

/**
 * Identidade visual de cada tecnica. O servidor manda um pacote MsgFx e cada
 * cliente desenha as particulas e toca o som, entao todos veem o mesmo efeito.
 */
public final class JJKFx {

    public static final int FX_STRIKE = 0;
    public static final int FX_DIVERGENT = 1;
    public static final int FX_BLUE = 2;
    public static final int FX_RED = 3;
    public static final int FX_PURPLE = 4;
    public static final int FX_SLASH = 5;
    public static final int FX_BLOOD = 6;
    public static final int FX_SPEECH = 7;
    public static final int FX_NAIL = 8;
    public static final int FX_RATIO = 9;
    public static final int FX_SWAP = 10;
    public static final int FX_SUMMON = 11;
    public static final int FX_HEAL = 12;
    public static final int FX_DOMAIN_START = 13;
    public static final int FX_DOMAIN_TICK = 14;
    public static final int FX_BLACK_FLASH = 15;
    public static final int FX_DODGE = 16;
    public static final int FX_CURSE_BOLT = 17;
    public static final int FX_TRANSFIG = 18;
    public static final int FX_SHIELD = 19;
    public static final int FX_OVERLOAD = 20;
    public static final int FX_GRADE_UP = 21;
    public static final int FX_INVASION = 22;
    public static final int FX_DOMAIN_END = 23;

    private static final Random RAND = new Random();

    private JJKFx() {
    }

    /** Envia o efeito para todos os clientes proximos (servidor). */
    public static void server(World w, int kind, double x, double y, double z, double a, double b, int count, String sound) {
        if (w == null || w.isRemote) return;
        JJKNetwork.sendFx(w, kind, x, y, z, a, b, count, sound);
    }

    /** Desenha o efeito no cliente. */
    public static void clientFx(World w, int kind, double x, double y, double z, double a, double b, int count) {
        if (w == null) return;
        switch (kind) {
            case FX_STRIKE:
                sparks(w, x, y, z, "magicCrit", 10, 0.4D);
                sparks(w, x, y, z, "reddust", 8, 0.3D, 0.35F, 0.0F, 0.6F);
                break;
            case FX_DIVERGENT:
                sparks(w, x, y, z, "largesmoke", 14, 0.5D);
                sparks(w, x, y, z, "reddust", 16, 0.6D, 0.8F, 0.1F, 0.1F);
                sparks(w, x, y, z, "crit", 12, 0.7D);
                break;
            case FX_BLUE:
                sphere(w, x, y, z, 1.8D, 30, 0.1F, 0.35F, 1.0F);
                sparks(w, x, y, z, "portal", 18, 0.6D);
                break;
            case FX_RED:
                sphere(w, x, y, z, 2.2D, 34, 1.0F, 0.1F, 0.1F);
                sparks(w, x, y, z, "flame", 12, 0.4D);
                break;
            case FX_PURPLE:
                beam(w, x, y, z, a, b, 1.0F, 0.1F, 1.0F, 26);
                sparks(w, x, y, z, "witchMagic", 20, 0.7D);
                break;
            case FX_SLASH:
                beam(w, x, y, z, a, b, 0.9F, 0.9F, 0.95F, 18);
                sparks(w, x, y, z, "crit", 10, 0.5D);
                break;
            case FX_BLOOD:
                sparks(w, x, y, z, "reddust", 22, 0.7D, 0.7F, 0.0F, 0.0F);
                sparks(w, x, y, z, "magicCrit", 8, 0.5D);
                break;
            case FX_SPEECH:
                sparks(w, x, y, z, "enchantmenttable", 16, 0.5D);
                sparks(w, x, y, z, "witchMagic", 12, 0.6D);
                break;
            case FX_NAIL:
                sparks(w, x, y, z, "explode", 2, 0.2D);
                sparks(w, x, y, z, "flame", 18, 0.7D);
                sparks(w, x, y, z, "crit", 14, 0.9D);
                break;
            case FX_RATIO:
                sparks(w, x, y, z, "crit", 20, 0.6D);
                sparks(w, x, y, z, "reddust", 12, 0.4D, 1.0F, 0.85F, 0.1F);
                break;
            case FX_SWAP:
                sparks(w, x, y, z, "portal", 24, 0.5D);
                if (a != 0 || b != 0) {
                    sparks(w, a, y, b, "portal", 24, 0.5D);
                    sparks(w, a, y, b, "witchMagic", 10, 0.6D);
                }
                break;
            case FX_SUMMON:
                sparks(w, x, y, z, "witchMagic", 22, 0.5D);
                sparks(w, x, y, z, "largesmoke", 18, 0.6D);
                break;
            case FX_HEAL:
                sparks(w, x, y, z, "heart", 8, 0.4D);
                sparks(w, x, y, z, "happyVillager", 10, 0.5D);
                break;
            case FX_DOMAIN_START:
                dome(w, x, y, z, Math.max(2.0D, a), 220);
                sparks(w, x, y, z, "hugeexplosion", 1, 0.0D);
                break;
            case FX_DOMAIN_TICK:
                dome(w, x, y, z, Math.max(2.0D, a), 26);
                break;
            case FX_DOMAIN_END:
                sparks(w, x, y, z, "largesmoke", 40, 1.2D);
                sparks(w, x, y, z, "portal", 40, 1.0D);
                break;
            case FX_BLACK_FLASH:
                sparks(w, x, y, z, "reddust", 40, 1.0D, 0.05F, 0.0F, 0.0F);
                sparks(w, x, y, z, "hugeexplosion", 1, 0.0D);
                sparks(w, x, y, z, "magicCrit", 30, 1.0D);
                break;
            case FX_DODGE:
                sparks(w, x, y, z, "largesmoke", 10, 0.3D);
                sparks(w, x, y, z, "portal", 6, 0.3D);
                break;
            case FX_CURSE_BOLT:
                beam(w, x, y, z, a, b, 0.55F, 0.0F, 0.7F, 12);
                sparks(w, x, y, z, "reddust", 8, 0.3D, 0.7F, 0.0F, 0.4F);
                break;
            case FX_TRANSFIG:
                sparks(w, x, y, z, "witchMagic", 24, 0.7D);
                sparks(w, x, y, z, "portal", 14, 0.5D);
                break;
            case FX_SHIELD:
                dome(w, x, y, z, 2.5D, 40);
                sparks(w, x, y, z, "enchantmenttable", 16, 0.5D);
                break;
            case FX_OVERLOAD:
                sparks(w, x, y, z, "smoke", 20, 0.4D);
                sparks(w, x, y, z, "flame", 8, 0.3D);
                break;
            case FX_GRADE_UP:
                sparks(w, x, y, z, "happyVillager", 30, 0.9D);
                sparks(w, x, y, z, "magicCrit", 24, 1.0D);
                sparks(w, x, y, z, "enchantmenttable", 20, 0.7D);
                break;
            case FX_INVASION:
                sparks(w, x, y, z, "largesmoke", 30, 0.9D);
                sparks(w, x, y, z, "flame", 16, 0.6D);
                sparks(w, x, y, z, "portal", 14, 0.8D);
                break;
            default:
                sparks(w, x, y, z, "magicCrit", count > 0 ? count : 8, 0.4D);
                break;
        }
    }

    // ------------------------------------------------------------------ primitivas

    private static void sparks(World w, double x, double y, double z, String particle, int n, double spread) {
        for (int i = 0; i < n; i++) {
            double vx = (RAND.nextDouble() - 0.5D) * spread;
            double vy = (RAND.nextDouble() - 0.5D) * spread;
            double vz = (RAND.nextDouble() - 0.5D) * spread;
            w.spawnParticle(particle, x + vx, y + vy, z + vz, vx, vy, vz);
        }
    }

    private static void sparks(World w, double x, double y, double z, String particle, int n, double spread,
            float r, float g, float b) {
        for (int i = 0; i < n; i++) {
            double vx = (RAND.nextDouble() - 0.5D) * spread;
            double vy = (RAND.nextDouble() - 0.5D) * spread;
            double vz = (RAND.nextDouble() - 0.5D) * spread;
            w.spawnParticle(particle, x + vx, y + vy, z + vz, r, g, b);
        }
    }

    private static void sphere(World w, double x, double y, double z, double radius, int points, float r, float g, float b) {
        for (int i = 0; i < points; i++) {
            double theta = RAND.nextDouble() * Math.PI * 2.0D;
            double phi = Math.acos(2.0D * RAND.nextDouble() - 1.0D);
            double rx = Math.sin(phi) * Math.cos(theta) * radius;
            double ry = Math.cos(phi) * radius * 0.6D;
            double rz = Math.sin(phi) * Math.sin(theta) * radius;
            w.spawnParticle("reddust", x + rx, y + ry, z + rz, r, g, b);
        }
    }

    private static void dome(World w, double x, double y, double z, double radius, int points) {
        for (int i = 0; i < points; i++) {
            double theta = RAND.nextDouble() * Math.PI * 2.0D;
            double phi = Math.acos(RAND.nextDouble());
            double rx = Math.sin(phi) * Math.cos(theta) * radius;
            double ry = Math.cos(phi) * radius * 0.7D;
            double rz = Math.sin(phi) * Math.sin(theta) * radius;
            w.spawnParticle("reddust", x + rx, y + ry, z + rz, 0.35F, 0.0F, 0.55F);
        }
    }

    private static void beam(World w, double x, double y, double z, double dx, double dz, float r, float g, float b, int points) {
        double len = Math.sqrt(dx * dx + dz * dz);
        if (len < 0.01D) {
            sphere(w, x, y, z, 1.0D, points, r, g, b);
            return;
        }
        for (int i = 0; i < points; i++) {
            double t = (double) i / (double) points;
            double px = x + dx * t;
            double pz = z + dz * t;
            w.spawnParticle("reddust", px, y, pz, r, g, b);
            if (i % 3 == 0) w.spawnParticle("portal", px, y + 0.2D, pz, 0.0D, 0.0D, 0.0D);
        }
    }

    /** Linha de particulas entre dois pontos (usada por tecnicas de corte). */
    public static void line(World w, double x1, double y1, double z1, double x2, double y2, double z2,
            float r, float g, float b, int points, String extra) {
        for (int i = 0; i <= points; i++) {
            double t = (double) i / (double) points;
            double px = x1 + (x2 - x1) * t;
            double py = y1 + (y2 - y1) * t;
            double pz = z1 + (z2 - z1) * t;
            w.spawnParticle("reddust", px, py, pz, r, g, b);
            if (extra != null && i % 4 == 0) w.spawnParticle(extra, px, py, pz, 0.0D, 0.0D, 0.0D);
        }
    }
}
