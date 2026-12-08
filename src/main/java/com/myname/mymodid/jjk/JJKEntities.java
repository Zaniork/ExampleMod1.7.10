package com.myname.mymodid.jjk;

import net.minecraft.entity.EnumCreatureType;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;

import com.myname.mymodid.jjk.entity.EntityCurse;
import com.myname.mymodid.jjk.entity.EntitySorcerer;

import cpw.mods.fml.common.registry.EntityRegistry;

/**
 * Registro e criacao de entidades do mod.
 */
public final class JJKEntities {

    private JJKEntities() {
    }

    public static void register(Object mod) {
        EntityRegistry.registerModEntity(EntityCurse.class, "jjk_curse", 0, mod, 96, 3, true);
        EntityRegistry.registerModEntity(EntitySorcerer.class, "jjk_sorcerer", 1, mod, 96, 3, true);

        if (JJKConfig.naturalSpawns) {
            EntityRegistry.addSpawn(EntityCurse.class, 8, 1, 2, EnumCreatureType.monster,
                    new BiomeGenBase[]{BiomeGenBase.plains, BiomeGenBase.forest, BiomeGenBase.taiga,
                        BiomeGenBase.jungle, BiomeGenBase.desert, BiomeGenBase.roofedForest});
        }
    }

    public static EntityCurse spawn(World w, double x, double y, double z, int tier, boolean friendly, String owner) {
        if (w == null || w.isRemote) return null;
        EntityCurse c = new EntityCurse(w, friendly);
        c.setLocationAndAngles(x, y, z, w.rand.nextFloat() * 360.0F, 0.0F);
        c.setTier(tier);
        c.setFriendly(friendly, owner);
        if (!w.spawnEntityInWorld(c)) return null;
        return c;
    }

    public static EntitySorcerer spawnSorcerer(World w, double x, double y, double z, int grade, boolean friendly,
            String owner) {
        if (w == null || w.isRemote) return null;
        EntitySorcerer s = new EntitySorcerer(w, friendly);
        s.setLocationAndAngles(x, y, z, w.rand.nextFloat() * 360.0F, 0.0F);
        s.setGrade(grade);
        s.setFriendly(friendly, owner);
        if (!w.spawnEntityInWorld(s)) return null;
        return s;
    }
}
