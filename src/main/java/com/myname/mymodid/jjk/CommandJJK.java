package com.myname.mymodid.jjk;

import net.minecraft.command.CommandBase;
import net.minecraft.command.ICommandSender;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ChatComponentText;

import com.myname.mymodid.jjk.entity.EntityCurse;

/**
 * /jjk status | clan <nome> | restriction <nome> | grade <0-5> | xp <n> |
 * mission | domain <id> | event | give | reset
 */
public class CommandJJK extends CommandBase {

    @Override
    public String getCommandName() {
        return "jjk";
    }

    @Override
    public String getCommandUsage(ICommandSender sender) {
        return "/jjk status|clan|restriction|grade|xp|mission|domain|event|give|reset";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 0;
    }

    @Override
    public void processCommand(ICommandSender sender, String[] args) {
        EntityPlayer p = sender instanceof EntityPlayer ? (EntityPlayer) sender : null;
        if (p == null) {
            sender.addChatMessage(new ChatComponentText("[JJK] Apenas jogadores podem usar esse comando."));
            return;
        }
        PlayerData d = PlayerData.get(p);
        if (d == null) return;

        String sub = args.length > 0 ? args[0].toLowerCase() : "status";

        if (sub.equals("status")) {
            p.addChatMessage(new ChatComponentText("[JJK] Grau: " + d.grade.display + "  XP: " + d.xp));
            p.addChatMessage(new ChatComponentText("[JJK] Energia: " + d.energy + "/" + d.maxEnergy
                    + "  Cla: " + d.clan.display + "  Restricao: " + d.restriction.display));
            p.addChatMessage(new ChatComponentText("[JJK] Black Flash: " + d.blackFlashCount
                    + " (mestria " + d.blackFlashMastery + "%)  Abates: " + d.curseKills
                    + "  Missoes: " + d.missionsDone));
            p.addChatMessage(new ChatComponentText("[JJK] Dominio: " + d.selectedDomain
                    + "  Recarga: " + (d.domainCooldown / 20) + "s"));
            p.addChatMessage(new ChatComponentText("[JJK] Treinos fis/ctrl/comb/res/per: " + d.tPhys + "/"
                    + d.tControl + "/" + d.tCombat + "/" + d.tResist + "/" + d.tPerc));
            p.addChatMessage(new ChatComponentText("[JJK] Missoes ativas: "
                    + (d.missionType < 0 ? "nenhuma" : Missions.name(d.missionType) + " ("
                            + d.missionProgress + "/" + d.missionTarget + ")")));
            d.sync();
            return;
        }

        boolean admin = sender.canCommandSenderUseCommand(2, getCommandName());

        if (sub.equals("clan")) {
            if (args.length < 2) {
                p.addChatMessage(new ChatComponentText("[JJK] Cla: " + d.clan.display + " - " + d.clan.desc));
                return;
            }
            Clan c = Clan.byName(args[1].toUpperCase());
            if (c == Clan.NONE) {
                p.addChatMessage(new ChatComponentText("[JJK] Cla invalido."));
                return;
            }
            if (!admin && d.clan != Clan.NONE) {
                p.addChatMessage(new ChatComponentText("[JJK] Voce ja escolheu um cla."));
                return;
            }
            d.clan = c;
            d.setClan(c);
            d.recalcMax();
            d.tell("Cla definido: " + c.display + " - " + c.desc);
            d.sync();
            return;
        }

        if (sub.equals("restriction")) {
            if (args.length < 2) {
                p.addChatMessage(new ChatComponentText("[JJK] Restricao: " + d.restriction.display + " - "
                        + d.restriction.desc));
                return;
            }
            Restriction r = Restriction.byName(args[1].toUpperCase());
            if (!admin && d.restriction != Restriction.NONE) {
                p.addChatMessage(new ChatComponentText("[JJK] Voce ja possui uma condicao especial."));
                return;
            }
            d.restriction = r;
            d.recalcMax();
            d.tell("Condicao especial: " + r.display + " - " + r.desc);
            d.sync();
            return;
        }

        if (sub.equals("grade") || sub.equals("xp") || sub.equals("reset") || sub.equals("give")) {
            if (!admin) {
                p.addChatMessage(new ChatComponentText("[JJK] Sem permissao."));
                return;
            }
        }

        if (sub.equals("grade")) {
            if (args.length < 2) return;
            int g = parseIntArg(args[1], 0, 0, 5);
            d.grade = Grade.byIndex(g);
            d.xp = Math.max(d.xp, d.grade.xpRequired);
            d.recalcMax();
            d.energy = d.maxEnergy;
            d.tell("Grau definido: " + d.grade.display);
            d.sync();
            return;
        }

        if (sub.equals("xp")) {
            if (args.length < 2) return;
            d.addXp(parseIntArg(args[1], 0, 0, 100000));
            d.sync();
            return;
        }

        if (sub.equals("mission")) {
            Missions.randomStart(p, d);
            d.sync();
            return;
        }

        if (sub.equals("domain")) {
            if (args.length < 2) {
                p.addChatMessage(new ChatComponentText("[JJK] Dominios: " + listDomains()));
                return;
            }
            int idx = Domains.indexOf(args[1]);
            if (idx < 0) {
                p.addChatMessage(new ChatComponentText("[JJK] Dominio invalido. " + listDomains()));
                return;
            }
            d.selectedDomain = Domains.get(idx).id;
            Domains.activate(p, d, idx);
            d.sync();
            return;
        }

        if (sub.equals("event")) {
            if (!admin) return;
            int tier = args.length > 1 ? parseIntArg(args[1], 2, 0, 4) : 2;
            EntityCurse c = JJKEntities.spawn(p.worldObj, p.posX + 3.0D, p.posY + 1.0D, p.posZ, tier, false, "");
            if (c != null) c.setAttackTarget((EntityPlayerMP) p);
            p.addChatMessage(new ChatComponentText("[JJK] Maldicao invocada (grau " + tier + ")."));
            return;
        }

        if (sub.equals("give")) {
            if (p != null) {
                JJKItems.give(p, new ItemStack(JJKItems.shard, 16));
                JJKItems.give(p, new ItemStack(JJKItems.sword));
                JJKItems.give(p, new ItemStack(JJKItems.scroll, 3));
                JJKItems.give(p, new ItemStack(JJKItems.talisman));
                JJKItems.give(p, new ItemStack(JJKItems.blindfold));
                JJKItems.give(p, new ItemStack(JJKItems.uniformHelmet));
                JJKItems.give(p, new ItemStack(JJKItems.uniformChest));
                JJKItems.give(p, new ItemStack(JJKItems.uniformLegs));
                JJKItems.give(p, new ItemStack(JJKItems.uniformBoots));
                JJKItems.give(p, new ItemStack(JJKItems.cursedObject, 3, 1));
                p.addChatMessage(new ChatComponentText("[JJK] Kit jujutsu recebido."));
            }
            return;
        }

        if (sub.equals("reset")) {
            d.energy = d.maxEnergy;
            d.exhaustion = 0;
            d.overload = 0;
            d.domainCooldown = 0;
            d.trainingType = -1;
            for (int i = 0; i < d.cooldowns.length; i++) d.cooldowns[i] = 0;
            d.tell("Estados resetados.");
            d.sync();
            return;
        }

        sender.addChatMessage(new ChatComponentText("[JJK] Uso: " + getCommandUsage(sender)));
    }

    private static int parseIntArg(String text, int def, int min, int max) {
        try {
            int v = Integer.parseInt(text.trim());
            if (v < min) v = min;
            if (v > max) v = max;
            return v;
        } catch (NumberFormatException e) {
            return def;
        }
    }

    private static String listDomains() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < Domains.ALL.size(); i++) {
            if (i > 0) sb.append(", ");
            sb.append(Domains.ALL.get(i).id);
        }
        return sb.toString();
    }
}
