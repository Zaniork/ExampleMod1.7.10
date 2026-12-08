package com.myname.mymodid.jjk;

import java.util.Random;

import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.chunk.IChunkProvider;

import cpw.mods.fml.common.IWorldGenerator;

/**
 * Gera pequenos santuarios amaldicoados (santuario da escola, altar e pedra
 * amaldicoada) em biomas de planicie/floresta. Raros, mas recompensadores.
 */
public class JJKWorldGen implements IWorldGenerator {

    @Override
    public void generate(Random random, int chunkX, int chunkZ, World world, IChunkProvider chunkGenerator,
            IChunkProvider chunkProvider) {
        if (world.provider.dimensionId != 0) return;
        if (random.nextInt(360) != 0) return;

        int x = chunkX * 16 + random.nextInt(16);
        int z = chunkZ * 16 + random.nextInt(16);
        BiomeGenBase biome = world.getBiomeGenForCoords(x, z);
        if (biome != BiomeGenBase.plains && biome != BiomeGenBase.forest && biome != BiomeGenBase.taiga
                && biome != BiomeGenBase.roofedForest) {
            return;
        }
        int y = 0;
        for (int yy = 130; yy > 3; yy--) {
            if (!world.isAirBlock(x, yy, z)) {
                y = yy + 1;
                break;
            }
        }
        if (y < 5 || y > 120) return;
        build(world, x, y, z);
    }

    private void build(World w, int x, int y, int z) {
        Block stone = JJKBlocks.cursedStone;
        if (stone == null || JJKBlocks.altar == null) return;

        for (int dx = -3; dx <= 3; dx++) {
            for (int dz = -3; dz <= 3; dz++) {
                if (Math.abs(dx) == 3 && Math.abs(dz) == 3) continue;
                w.setBlock(x + dx, y - 1, z + dz, stone, 0, 2);
            }
        }

        w.setBlock(x, y, z, JJKBlocks.altar, 0, 3);

        int[][] corners = {{-2, -2}, {2, -2}, {-2, 2}, {2, 2}};
        for (int i = 0; i < corners.length; i++) {
            int px = x + corners[i][0];
            int pz = z + corners[i][1];
            for (int h = 0; h < 3; h++) {
                w.setBlock(px, y + h, pz, stone, 0, 3);
            }
            w.setBlock(px, y + 3, pz, Blocks.glowstone, 0, 3);
        }

        w.setBlock(x - 1, y, z, stone, 0, 3);
        w.setBlock(x + 1, y, z, stone, 0, 3);
        w.setBlock(x, y, z - 1, stone, 0, 3);
        w.setBlock(x, y, z + 1, stone, 0, 3);
        w.setBlock(x, y + 3, z, Blocks.glowstone, 0, 3);
    }
}
