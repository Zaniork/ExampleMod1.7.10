package com.myname.mymodid.jjk;

import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemSword;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.ChatComponentText;
import net.minecraft.world.World;
import net.minecraftforge.common.util.EnumHelper;

import com.myname.mymodid.jjk.entity.EntityCurse;

import cpw.mods.fml.common.registry.GameRegistry;

/**
 * Itens, ferramentas amaldicoadas, uniforme, objetos amaldicoados e receitas.
 * Texturas vanilla sao reutilizadas para o mod funcionar sem pasta de assets.
 */
public final class JJKItems {

    public static final Item.ToolMaterial CURSED_TOOL = makeToolMaterial();

    public static final CreativeTabs TAB = new CreativeTabs("jujutsukaisen") {
        @Override
        public Item getTabIconItem() {
            return finger;
        }
    };

    public static Item shard;
    public static Item finger;
    public static Item scroll;
    public static Item weights;
    public static Item talisman;
    public static Item cursedObject;
    public static Item blindfold;
    public static Item sword;
    public static Item staff;
    public static Item uniformHelmet;
    public static Item uniformChest;
    public static Item uniformLegs;
    public static Item uniformBoots;

    private JJKItems() {
    }

    private static Item.ToolMaterial makeToolMaterial() {
        try {
            Item.ToolMaterial m = EnumHelper.addToolMaterial("JJK_CURSED", 3, 1400, 8.0F, 3.0F, 18);
            if (m != null) return m;
        } catch (Throwable t) {
            System.out.println("[JJK] Falha ao criar material amaldicoado, usando ferro: " + t);
        }
        return Item.ToolMaterial.IRON;
    }

    public static void register() {
        shard = new ItemShard();
        finger = new ItemFinger();
        scroll = new ItemScroll();
        weights = new ItemWeights();
        talisman = new ItemTalisman();
        cursedObject = new ItemCursedObject();
        blindfold = new ItemBlindfold();
        sword = new ItemCursedSword();
        staff = new ItemCursedStaff();
        uniformHelmet = new ItemUniform(0, "jjk.uniform_helmet", "iron_helmet");
        uniformChest = new ItemUniform(1, "jjk.uniform_chest", "iron_chestplate");
        uniformLegs = new ItemUniform(2, "jjk.uniform_legs", "iron_leggings");
        uniformBoots = new ItemUniform(3, "jjk.uniform_boots", "iron_boots");

        GameRegistry.registerItem(shard, "jjk_shard");
        GameRegistry.registerItem(finger, "jjk_finger");
        GameRegistry.registerItem(scroll, "jjk_scroll");
        GameRegistry.registerItem(weights, "jjk_weights");
        GameRegistry.registerItem(talisman, "jjk_talisman");
        GameRegistry.registerItem(cursedObject, "jjk_cursed_object");
        GameRegistry.registerItem(blindfold, "jjk_blindfold");
        GameRegistry.registerItem(sword, "jjk_cursed_sword");
        GameRegistry.registerItem(staff, "jjk_cursed_staff");
        GameRegistry.registerItem(uniformHelmet, "jjk_uniform_helmet");
        GameRegistry.registerItem(uniformChest, "jjk_uniform_chest");
        GameRegistry.registerItem(uniformLegs, "jjk_uniform_legs");
        GameRegistry.registerItem(uniformBoots, "jjk_uniform_boots");

        GameRegistry.addShapelessRecipe(new ItemStack(shard, 3), new Object[]{Items.redstone, Items.glowstone_dust});
        GameRegistry.addRecipe(new ItemStack(sword), new Object[]{" S ", " S ", " T ", 'S', shard, 'T', Items.stick});
        GameRegistry.addRecipe(new ItemStack(staff), new Object[]{"  S", " T ", "T  ", 'S', shard, 'T', Items.stick});
        GameRegistry.addShapelessRecipe(new ItemStack(scroll), new Object[]{Items.paper, Items.feather, shard});
        GameRegistry.addShapelessRecipe(new ItemStack(weights), new Object[]{Items.iron_ingot, Items.iron_ingot,
            Items.iron_ingot, shard});
        GameRegistry.addShapelessRecipe(new ItemStack(talisman), new Object[]{Items.paper, Items.gold_nugget, shard});
        GameRegistry.addShapelessRecipe(new ItemStack(blindfold), new Object[]{Blocks.wool, shard});
        GameRegistry.addRecipe(new ItemStack(uniformHelmet), new Object[]{"SSS", "S S", 'S', shard});
        GameRegistry.addRecipe(new ItemStack(uniformChest), new Object[]{"S S", "SSS", "SSS", 'S', shard});
        GameRegistry.addRecipe(new ItemStack(uniformLegs), new Object[]{"SSS", "S S", "S S", 'S', shard});
        GameRegistry.addRecipe(new ItemStack(uniformBoots), new Object[]{"S S", "S S", 'S', shard});
    }

    public static int uniformPieces(EntityPlayer p) {
        int n = 0;
        ItemStack[] armor = p.inventory.armorInventory;
        for (int i = 0; i < armor.length; i++) {
            if (armor[i] != null && armor[i].getItem() instanceof ItemUniform) n++;
        }
        return n;
    }

    public static void give(EntityPlayer p, ItemStack st) {
        if (!p.inventory.addItemStackToInventory(st)) p.dropPlayerItemWithRandomChoice(st, false);
    }

    // ------------------------------------------------------------------ itens base

    public static class ItemBase extends Item {
        private final String display;

        public ItemBase(String name, String display, String texture) {
            this.display = display;
            setUnlocalizedName("jjk." + name);
            setTextureName(texture);
            setCreativeTab(TAB);
        }

        @Override
        public String getItemStackDisplayName(ItemStack stack) {
            return display;
        }
    }

    public static class ItemShard extends ItemBase {
        public ItemShard() {
            super("shard", "Fragmento de Energia Amaldicoada", "redstone");
        }

        @Override
        public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer p) {
            if (!world.isRemote) {
                PlayerData d = PlayerData.get(p);
                if (d == null) return stack;
                d.energy = Math.min(d.maxEnergy, d.energy + 25);
                d.addXp(5);
                Missions.onShard(p, d);
                p.addChatMessage(new ChatComponentText("[JJK] +25 de energia amaldicoada."));
                JJKFx.server(world, JJKFx.FX_HEAL, p.posX, p.posY + 1.0D, p.posZ, 0, 0, 8, "random.orb");
                d.sync();
                stack.stackSize--;
            }
            return stack;
        }
    }

    public static class ItemFinger extends ItemBase {
        public ItemFinger() {
            super("finger", "Dedo de Sukuna", "rotten_flesh");
            setMaxStackSize(1);
        }

        @Override
        public boolean hasEffect(ItemStack stack) {
            return true;
        }

        @Override
        public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer p) {
            if (!world.isRemote) {
                PlayerData d = PlayerData.get(p);
                if (d == null) return stack;
                if (d.knows("dismantle")) {
                    p.addChatMessage(new ChatComponentText("[JJK] Voce ja absorveu esse poder."));
                    return stack;
                }
                d.unlock("dismantle");
                d.unlock("cleave");
                d.bonusEnergy += 40;
                d.recalcMax();
                d.energy = d.maxEnergy;
                d.addXp(150);
                p.addChatMessage(new ChatComponentText(
                        "[JJK] O dedo de Sukuna pulsa. Dismantle e Cleave desbloqueados. +40 energia maxima."));
                JJKNetwork.toast(p, "DEDO DE SUKUNA ABSORVIDO", 0xFFFF1744);
                JJKFx.server(world, JJKFx.FX_BLACK_FLASH, p.posX, p.posY + 1.0D, p.posZ, 0, 0, 40, "mob.wither.spawn");
                if (world.rand.nextInt(100) < 20) {
                    EntityCurse c = JJKEntities.spawn(world, p.posX + 2.0D, p.posY, p.posZ + 2.0D, 4, false, "");
                    if (c != null) {
                        p.addChatMessage(new ChatComponentText("[JJK] Uma maldicao de grau especial sentiu o dedo!"));
                    }
                }
                d.sync();
                stack.stackSize--;
            }
            return stack;
        }
    }

    public static class ItemScroll extends ItemBase {
        public ItemScroll() {
            super("scroll", "Pergaminho de Missao", "paper");
        }

        @Override
        public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer p) {
            if (!world.isRemote) {
                PlayerData d = PlayerData.get(p);
                if (d != null) {
                    Missions.randomStart(p, d);
                    JJKNetwork.openMenu(p);
                    d.sync();
                }
            }
            return stack;
        }
    }

    public static class ItemWeights extends ItemBase {
        public ItemWeights() {
            super("weights", "Pesos de Treinamento", "iron_ingot");
        }

        @Override
        public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer p) {
            if (!world.isRemote) {
                PlayerData d = PlayerData.get(p);
                if (d != null) Training.start(p, d, 0);
            }
            return stack;
        }
    }

    public static class ItemTalisman extends ItemBase {
        public ItemTalisman() {
            super("talisman", "Talisma da Tecnica Reversa", "paper");
        }

        @Override
        public boolean hasEffect(ItemStack stack) {
            return true;
        }

        @Override
        public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer p) {
            if (!world.isRemote) {
                PlayerData d = PlayerData.get(p);
                if (d == null) return stack;
                d.unlock("reverse_self");
                d.unlock("reverse_other");
                p.heal(8.0F);
                p.addPotionEffect(new PotionEffect(Potion.regeneration.id, 100, 1));
                p.addChatMessage(new ChatComponentText("[JJK] Tecnica Amaldicoada Reversa aprendida."));
                JJKFx.server(world, JJKFx.FX_HEAL, p.posX, p.posY + 1.0D, p.posZ, 0, 0, 20, "random.levelup");
                d.sync();
                stack.stackSize--;
            }
            return stack;
        }
    }

    public static class ItemCursedObject extends ItemBase {
        public ItemCursedObject() {
            super("cursed_object", "Objeto Amaldicoado", "ender_pearl");
            setHasSubtypes(true);
            setMaxStackSize(8);
        }

        @Override
        public String getItemStackDisplayName(ItemStack stack) {
            int meta = stack.getItemDamage();
            if (meta == 0) return "Objeto Amaldicoado (Grau 4)";
            if (meta == 1) return "Objeto Amaldicoado (Grau 1)";
            return "Objeto Amaldicoado (Especial)";
        }

        @Override
        public boolean hasEffect(ItemStack stack) {
            return stack.getItemDamage() >= 2;
        }

        @Override
        public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer p) {
            if (!world.isRemote) {
                PlayerData d = PlayerData.get(p);
                if (d == null) return stack;
                int meta = Math.min(2, stack.getItemDamage());
                d.addXp(60 + meta * 90);
                d.bonusEnergy += 8 + meta * 12;
                d.recalcMax();
                d.energy = d.maxEnergy;
                p.addChatMessage(new ChatComponentText("[JJK] Objeto amaldicoado consumido. Poder absorvido."));
                int chance = 20 + meta * 30;
                if (world.rand.nextInt(100) < chance) {
                    EntityCurse c = JJKEntities.spawn(world, p.posX + 2.0D, p.posY, p.posZ, meta * 2, false, "");
                    if (c != null) p.addChatMessage(new ChatComponentText(
                            "[JJK] O objeto liberou uma maldicao ao ser consumido!"));
                }
                JJKFx.server(world, JJKFx.FX_TRANSFIG, p.posX, p.posY + 1.0D, p.posZ, 0, 0, 20, "random.fizz");
                d.sync();
                stack.stackSize--;
            }
            return stack;
        }
    }

    public static class ItemBlindfold extends ItemBase {
        public ItemBlindfold() {
            super("blindfold", "Venda de Concentracao", "string");
        }

        @Override
        public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer p) {
            if (!world.isRemote) {
                PlayerData d = PlayerData.get(p);
                if (d == null) return stack;
                if (d.blindfoldCooldown > 0) {
                    p.addChatMessage(new ChatComponentText("[JJK] Concentracao em recarga ("
                            + (d.blindfoldCooldown / 20 + 1) + "s)."));
                    return stack;
                }
                d.blindfoldCooldown = 600;
                d.energy = d.maxEnergy;
                d.exhaustion = 0;
                p.addPotionEffect(new PotionEffect(Potion.nightVision.id, 600, 0));
                p.addPotionEffect(new PotionEffect(Potion.regeneration.id, 100, 0));
                p.addChatMessage(new ChatComponentText("[JJK] Fluxo de energia restaurado pela concentracao."));
                JJKFx.server(world, JJKFx.FX_SHIELD, p.posX, p.posY + 1.0D, p.posZ, 0, 0, 20, "random.orb");
                d.sync();
            }
            return stack;
        }
    }

    public static class ItemCursedSword extends ItemSword {
        public ItemCursedSword() {
            super(CURSED_TOOL);
            setUnlocalizedName("jjk.cursed_sword");
            setTextureName("iron_sword");
            setCreativeTab(TAB);
        }

        @Override
        public String getItemStackDisplayName(ItemStack stack) {
            return "Espada Amaldicoada (Slaughter Demon)";
        }

        @Override
        public boolean hasEffect(ItemStack stack) {
            return true;
        }
    }

    public static class ItemCursedStaff extends ItemSword {
        public ItemCursedStaff() {
            super(CURSED_TOOL);
            setUnlocalizedName("jjk.cursed_staff");
            setTextureName("blaze_rod");
            setCreativeTab(TAB);
        }

        @Override
        public String getItemStackDisplayName(ItemStack stack) {
            return "Ferramenta Amaldicoada (Playful Cloud)";
        }
    }

    public static class ItemUniform extends ItemArmor {
        private final int slot;

        public ItemUniform(int armorType, String name, String texture) {
            super(ItemArmor.ArmorMaterial.IRON, 2, armorType);
            this.slot = armorType;
            setUnlocalizedName(name);
            setTextureName(texture);
            setCreativeTab(TAB);
        }

        @Override
        public String getItemStackDisplayName(ItemStack stack) {
            switch (slot) {
                case 0: return "Uniforme Jujutsu (Cabeca)";
                case 1: return "Uniforme Jujutsu (Peito)";
                case 2: return "Uniforme Jujutsu (Pernas)";
                default: return "Uniforme Jujutsu (Pes)";
            }
        }

        @Override
        public void onArmorTick(World world, EntityPlayer p, ItemStack stack) {
            if (world.isRemote) return;
            if (p.ticksExisted % 40 == 0) {
                PlayerData d = PlayerData.get(p);
                if (d != null) {
                    d.energy = Math.min(d.maxEnergy, d.energy + 2);
                    if (uniformPieces(p) >= 4) d.energy = Math.min(d.maxEnergy, d.energy + 2);
                }
            }
        }
    }
}
