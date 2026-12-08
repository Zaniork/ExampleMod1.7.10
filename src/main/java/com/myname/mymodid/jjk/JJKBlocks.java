package com.myname.mymodid.jjk;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

import com.myname.mymodid.jjk.entity.EntityCurse;

import cpw.mods.fml.common.registry.GameRegistry;

/**
 * Blocos: altar amaldicoado (invoca maldicoes) e pedra amaldicoada (estruturas).
 */
public final class JJKBlocks {

    public static Block altar;
    public static Block cursedStone;

    private JJKBlocks() {
    }

    public static void register() {
        altar = new BlockAltar();
        cursedStone = new BlockCursedStone();
        GameRegistry.registerBlock(altar, "jjk_altar");
        GameRegistry.registerBlock(cursedStone, "jjk_cursed_stone");
    }

    public static void registerRecipes() {
        if (altar == null || cursedStone == null || JJKItems.shard == null) return;
        GameRegistry.addRecipe(new ItemStack(altar), new Object[]{"SSS", "SNS", "SSS", 'S', JJKItems.shard,
            'N', Items.nether_star});
        GameRegistry.addRecipe(new ItemStack(cursedStone, 4), new Object[]{"NN", "NN", 'N', Blocks.netherrack});
    }

    public static class BlockAltar extends Block {
        public BlockAltar() {
            super(Material.rock);
            setBlockName("jjk.altar");
            setBlockTextureName("obsidian");
            setHardness(4.0F);
            setResistance(40.0F);
            setStepSound(Block.soundTypeStone);
            setLightLevel(0.7F);
            setCreativeTab(JJKItems.TAB);
        }

        @Override
        public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer p, int side, float hx,
                float hy, float hz) {
            if (world.isRemote) return true;
            PlayerData d = PlayerData.get(p);
            if (d == null) return true;
            if (p.isSneaking()) {
                EntityCurse boss = JJKEntities.spawn(world, x + 0.5D, y + 1.0D, z + 0.5D, 4, false, "");
                if (boss != null) {
                    boss.setCustomNameTag("Maldicao do Altar");
                    p.addChatMessage(new net.minecraft.util.ChatComponentText(
                            "[JJK] O altar liberta uma maldicao de grau especial!"));
                    JJKNetwork.toast(p, "MALDICAO DE GRAU ESPECIAL", 0xFFFF1744);
                    JJKFx.server(world, JJKFx.FX_INVASION, x + 0.5D, y + 1.0D, z + 0.5D, 0, 0, 40,
                            "mob.wither.spawn");
                }
            } else {
                int tier = 1 + world.rand.nextInt(2);
                for (int i = 0; i < 2; i++) {
                    JJKEntities.spawn(world, x + 0.5D + world.rand.nextDouble() - 0.5D, y + 1.0D,
                            z + 0.5D + world.rand.nextDouble() - 0.5D, tier, false, "");
                }
                p.addChatMessage(new net.minecraft.util.ChatComponentText(
                        "[JJK] O altar pulsa e maldicoes surgem. (Agache + clique para o chefe)"));
                JJKFx.server(world, JJKFx.FX_INVASION, x + 0.5D, y + 1.5D, z + 0.5D, 0, 0, 24, "mob.wither.idle");
            }
            return true;
        }
    }

    public static class BlockCursedStone extends Block {
        public BlockCursedStone() {
            super(Material.rock);
            setBlockName("jjk.cursed_stone");
            setBlockTextureName("netherrack");
            setHardness(2.0F);
            setResistance(10.0F);
            setStepSound(Block.soundTypeStone);
            setCreativeTab(JJKItems.TAB);
        }
    }
}
