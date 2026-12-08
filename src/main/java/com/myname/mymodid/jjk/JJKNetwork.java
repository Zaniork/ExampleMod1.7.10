package com.myname.mymodid.jjk;

import java.util.concurrent.ConcurrentLinkedQueue;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.world.World;

import com.myname.mymodid.JujutsuKaisenMod;

import cpw.mods.fml.common.network.ByteBufUtils;
import cpw.mods.fml.common.network.NetworkRegistry;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import cpw.mods.fml.common.network.simpleimpl.SimpleNetworkWrapper;
import cpw.mods.fml.relauncher.Side;
import io.netty.buffer.ByteBuf;

/**
 * Comunicacao cliente/servidor. O cliente apenas pede acoes; toda a validacao
 * (energia, recarga, grau, alcance, dano) acontece no servidor.
 */
public final class JJKNetwork {

    public static SimpleNetworkWrapper NET;
    public static final ConcurrentLinkedQueue<Runnable> CLIENT_TASKS = new ConcurrentLinkedQueue<Runnable>();

    private JJKNetwork() {
    }

    public static void init() {
        NET = NetworkRegistry.INSTANCE.newSimpleChannel("jjk");
        NET.registerMessage(HandlerSync.class, MsgSync.class, 0, Side.CLIENT);
        NET.registerMessage(HandlerUse.class, MsgUse.class, 1, Side.SERVER);
        NET.registerMessage(HandlerFx.class, MsgFx.class, 2, Side.CLIENT);
        NET.registerMessage(HandlerToast.class, MsgToast.class, 3, Side.CLIENT);
        NET.registerMessage(HandlerAction.class, MsgAction.class, 4, Side.SERVER);
        NET.registerMessage(HandlerMenu.class, MsgMenu.class, 5, Side.CLIENT);
        NET.registerMessage(HandlerFlash.class, MsgFlash.class, 6, Side.CLIENT);
    }

    // ------------------------------------------------------------------ mensagens

    public static class MsgSync implements IMessage {
        public int energy, maxEnergy, xp, grade, clan, restriction, selectedIndex, unlockedCount;
        public int selectedCooldown, domainIndex, domainCooldown, domainTicks, mastery, combo;
        public int missionType, missionProgress, missionTarget, missionReward;
        public int trainingType, trainingTicks, trainingDuration;
        public int tPhys, tControl, tCombat, tResist, tPerc, curseKills, missionsDone, blackFlashCount;
        public String unlocked = "";

        public MsgSync() {
        }

        @Override
        public void toBytes(ByteBuf b) {
            b.writeInt(energy);
            b.writeInt(maxEnergy);
            b.writeInt(xp);
            b.writeInt(grade);
            b.writeInt(clan);
            b.writeInt(restriction);
            b.writeInt(selectedIndex);
            b.writeInt(unlockedCount);
            b.writeInt(selectedCooldown);
            b.writeInt(domainIndex);
            b.writeInt(domainCooldown);
            b.writeInt(domainTicks);
            b.writeInt(mastery);
            b.writeInt(combo);
            b.writeInt(missionType);
            b.writeInt(missionProgress);
            b.writeInt(missionTarget);
            b.writeInt(missionReward);
            b.writeInt(trainingType);
            b.writeInt(trainingTicks);
            b.writeInt(trainingDuration);
            b.writeInt(tPhys);
            b.writeInt(tControl);
            b.writeInt(tCombat);
            b.writeInt(tResist);
            b.writeInt(tPerc);
            b.writeInt(curseKills);
            b.writeInt(missionsDone);
            b.writeInt(blackFlashCount);
            ByteBufUtils.writeUTF8String(b, unlocked == null ? "" : unlocked);
        }

        @Override
        public void fromBytes(ByteBuf b) {
            energy = b.readInt();
            maxEnergy = b.readInt();
            xp = b.readInt();
            grade = b.readInt();
            clan = b.readInt();
            restriction = b.readInt();
            selectedIndex = b.readInt();
            unlockedCount = b.readInt();
            selectedCooldown = b.readInt();
            domainIndex = b.readInt();
            domainCooldown = b.readInt();
            domainTicks = b.readInt();
            mastery = b.readInt();
            combo = b.readInt();
            missionType = b.readInt();
            missionProgress = b.readInt();
            missionTarget = b.readInt();
            missionReward = b.readInt();
            trainingType = b.readInt();
            trainingTicks = b.readInt();
            trainingDuration = b.readInt();
            tPhys = b.readInt();
            tControl = b.readInt();
            tCombat = b.readInt();
            tResist = b.readInt();
            tPerc = b.readInt();
            curseKills = b.readInt();
            missionsDone = b.readInt();
            blackFlashCount = b.readInt();
            unlocked = ByteBufUtils.readUTF8String(b);
        }
    }

    public static class MsgUse implements IMessage {
        public int action;
        public int arg;

        public MsgUse() {
        }

        public MsgUse(int action, int arg) {
            this.action = action;
            this.arg = arg;
        }

        @Override
        public void toBytes(ByteBuf b) {
            b.writeInt(action);
            b.writeInt(arg);
        }

        @Override
        public void fromBytes(ByteBuf b) {
            action = b.readInt();
            arg = b.readInt();
        }
    }

    public static class MsgAction implements IMessage {
        public int action;
        public int arg;

        public MsgAction() {
        }

        public MsgAction(int action, int arg) {
            this.action = action;
            this.arg = arg;
        }

        @Override
        public void toBytes(ByteBuf b) {
            b.writeInt(action);
            b.writeInt(arg);
        }

        @Override
        public void fromBytes(ByteBuf b) {
            action = b.readInt();
            arg = b.readInt();
        }
    }

    public static class MsgFx implements IMessage {
        public int kind;
        public double x, y, z, a, b;
        public int count;
        public String sound = "";

        public MsgFx() {
        }

        @Override
        public void toBytes(ByteBuf buf) {
            buf.writeInt(kind);
            buf.writeDouble(x);
            buf.writeDouble(y);
            buf.writeDouble(z);
            buf.writeDouble(a);
            buf.writeDouble(b);
            buf.writeInt(count);
            ByteBufUtils.writeUTF8String(buf, sound == null ? "" : sound);
        }

        @Override
        public void fromBytes(ByteBuf b) {
            kind = b.readInt();
            x = b.readDouble();
            y = b.readDouble();
            z = b.readDouble();
            a = b.readDouble();
            this.b = b.readDouble();
            count = b.readInt();
            sound = ByteBufUtils.readUTF8String(b);
        }
    }

    public static class MsgToast implements IMessage {
        public String text = "";
        public int color;

        public MsgToast() {
        }

        public MsgToast(String text, int color) {
            this.text = text;
            this.color = color;
        }

        @Override
        public void toBytes(ByteBuf b) {
            ByteBufUtils.writeUTF8String(b, text == null ? "" : text);
            b.writeInt(color);
        }

        @Override
        public void fromBytes(ByteBuf b) {
            text = ByteBufUtils.readUTF8String(b);
            color = b.readInt();
        }
    }

    public static class MsgMenu implements IMessage {
        public MsgMenu() {
        }

        @Override
        public void toBytes(ByteBuf b) {
        }

        @Override
        public void fromBytes(ByteBuf b) {
        }
    }

    public static class MsgFlash implements IMessage {
        public MsgFlash() {
        }

        @Override
        public void toBytes(ByteBuf b) {
        }

        @Override
        public void fromBytes(ByteBuf b) {
        }
    }

    // ------------------------------------------------------------------ handlers

    public static class HandlerSync implements IMessageHandler<MsgSync, IMessage> {
        @Override
        public IMessage onMessage(final MsgSync m, MessageContext ctx) {
            CLIENT_TASKS.add(new Runnable() {
                @Override
                public void run() {
                    JujutsuKaisenMod.proxy.handleSync(m);
                }
            });
            return null;
        }
    }

    public static class HandlerFx implements IMessageHandler<MsgFx, IMessage> {
        @Override
        public IMessage onMessage(final MsgFx m, MessageContext ctx) {
            CLIENT_TASKS.add(new Runnable() {
                @Override
                public void run() {
                    JujutsuKaisenMod.proxy.handleFx(m);
                }
            });
            return null;
        }
    }

    public static class HandlerToast implements IMessageHandler<MsgToast, IMessage> {
        @Override
        public IMessage onMessage(final MsgToast m, MessageContext ctx) {
            CLIENT_TASKS.add(new Runnable() {
                @Override
                public void run() {
                    JujutsuKaisenMod.proxy.handleToast(m);
                }
            });
            return null;
        }
    }

    public static class HandlerMenu implements IMessageHandler<MsgMenu, IMessage> {
        @Override
        public IMessage onMessage(MsgMenu m, MessageContext ctx) {
            CLIENT_TASKS.add(new Runnable() {
                @Override
                public void run() {
                    JujutsuKaisenMod.proxy.openMenu();
                }
            });
            return null;
        }
    }

    public static class HandlerFlash implements IMessageHandler<MsgFlash, IMessage> {
        @Override
        public IMessage onMessage(MsgFlash m, MessageContext ctx) {
            CLIENT_TASKS.add(new Runnable() {
                @Override
                public void run() {
                    JujutsuKaisenMod.proxy.flash();
                }
            });
            return null;
        }
    }

    public static class HandlerUse implements IMessageHandler<MsgUse, IMessage> {
        @Override
        public IMessage onMessage(final MsgUse m, MessageContext ctx) {
            final EntityPlayerMP p = ctx.getServerHandler().playerEntity;
            if (p == null) return null;
            JujutsuKaisenMod.queue(new Runnable() {
                @Override
                public void run() {
                    handleUse(p, m);
                }
            });
            return null;
        }
    }

    public static class HandlerAction implements IMessageHandler<MsgAction, IMessage> {
        @Override
        public IMessage onMessage(final MsgAction m, MessageContext ctx) {
            final EntityPlayerMP p = ctx.getServerHandler().playerEntity;
            if (p == null) return null;
            JujutsuKaisenMod.queue(new Runnable() {
                @Override
                public void run() {
                    handleAction(p, m);
                }
            });
            return null;
        }
    }

    // ------------------------------------------------------------------ logica do servidor

    public static void handleUse(EntityPlayer p, MsgUse m) {
        PlayerData d = PlayerData.get(p);
        if (d == null) return;
        switch (m.action) {
            case 0:
                Techniques.use(p, d, m.arg);
                break;
            case 1:
                Domains.activate(p, d, m.arg);
                break;
            case 2:
                CombatSystem.dodge(p, d);
                break;
            case 3:
                CombatSystem.heavyPrepare(p, d);
                break;
            case 4:
                openMenu(p);
                break;
            case 5:
                Techniques.cycle(p, d);
                break;
            default:
                Techniques.useSelected(p, d);
                break;
        }
    }

    public static void handleAction(EntityPlayer p, MsgAction m) {
        PlayerData d = PlayerData.get(p);
        if (d == null) return;
        switch (m.action) {
            case 0:
                Techniques.learn(p, d, m.arg);
                break;
            case 1: {
                Techniques.Def def = Techniques.get(m.arg);
                if (def != null && d.knows(def.id)) {
                    d.selected = def.id;
                    d.sync();
                }
                break;
            }
            case 2:
                Training.start(p, d, m.arg);
                break;
            case 3:
                Missions.randomStart(p, d);
                break;
            case 4:
                Missions.abandon(p, d);
                break;
            case 5: {
                Domains.Def def = Domains.get(m.arg);
                if (def != null) {
                    d.selectedDomain = def.id;
                    d.sync();
                }
                break;
            }
            case 6:
                d.sync();
                break;
            case 7:
                Domains.activate(p, d, m.arg);
                break;
            case 8: {
                Clan[] clans = Clan.values();
                if (m.arg >= 0 && m.arg < clans.length && clans[m.arg] != Clan.NONE) {
                    boolean admin = p instanceof EntityPlayerMP
                            && ((EntityPlayerMP) p).canCommandSenderUseCommand(2, "jjk");
                    if (d.clan != Clan.NONE && !admin) {
                        d.tell("Voce ja escolheu um cla. Apenas administradores podem trocar.");
                        return;
                    }
                    d.clan = clans[m.arg];
                    d.setClan(clans[m.arg]);
                    d.recalcMax();
                    d.energy = d.maxEnergy;
                    d.sync();
                }
                break;
            }
            default:
                break;
        }
    }

    // ------------------------------------------------------------------ envio

    public static void sync(EntityPlayer p) {
        if (p instanceof EntityPlayerMP) {
            syncTo(PlayerData.get(p), (EntityPlayerMP) p);
        }
    }

    public static void syncTo(PlayerData d, EntityPlayerMP p) {
        if (d == null || p == null || NET == null) return;
        NET.sendTo(build(d), p);
    }

    public static MsgSync build(PlayerData d) {
        MsgSync m = new MsgSync();
        m.energy = d.energy;
        m.maxEnergy = d.maxEnergy;
        m.xp = d.xp;
        m.grade = d.grade.ordinal();
        m.clan = d.clan.ordinal();
        m.restriction = d.restriction.ordinal();
        m.selectedIndex = Math.max(0, Techniques.indexOf(d.selected));
        m.unlockedCount = d.unlocked.size();
        m.selectedCooldown = d.cooldowns.length > m.selectedIndex ? d.cooldowns[m.selectedIndex] : 0;
        m.domainIndex = Math.max(0, Domains.indexOf(d.selectedDomain));
        m.domainCooldown = d.domainCooldown;
        m.domainTicks = d.domainTicks;
        m.mastery = d.blackFlashMastery;
        m.combo = d.combo;
        m.missionType = d.missionType;
        m.missionProgress = d.missionProgress;
        m.missionTarget = d.missionTarget;
        m.missionReward = d.missionReward;
        m.trainingType = d.trainingType;
        m.trainingTicks = d.trainingTicks;
        m.trainingDuration = d.trainingType >= 0 ? Training.duration(d.trainingType) : 0;
        m.tPhys = d.tPhys;
        m.tControl = d.tControl;
        m.tCombat = d.tCombat;
        m.tResist = d.tResist;
        m.tPerc = d.tPerc;
        m.curseKills = d.curseKills;
        m.missionsDone = d.missionsDone;
        m.blackFlashCount = d.blackFlashCount;
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < d.unlocked.size(); i++) {
            if (i > 0) sb.append(',');
            sb.append(d.unlocked.get(i));
        }
        m.unlocked = sb.toString();
        return m;
    }

    public static void sendFx(World w, int kind, double x, double y, double z, double a, double b, int count,
            String sound) {
        if (w == null || w.isRemote || NET == null) return;
        MsgFx m = new MsgFx();
        m.kind = kind;
        m.x = x;
        m.y = y;
        m.z = z;
        m.a = a;
        m.b = b;
        m.count = count;
        m.sound = sound == null ? "" : sound;
        NET.sendToAllAround(m, new NetworkRegistry.TargetPoint(w.provider.dimensionId, x, y, z, 96.0D));
    }

    public static void toast(EntityPlayer p, String text, int color) {
        if (!(p instanceof EntityPlayerMP) || NET == null) return;
        NET.sendTo(new MsgToast(text, color), (EntityPlayerMP) p);
    }

    public static void openMenu(EntityPlayer p) {
        if (!(p instanceof EntityPlayerMP) || NET == null) return;
        NET.sendTo(new MsgMenu(), (EntityPlayerMP) p);
    }

    public static void flash(EntityPlayer p) {
        if (!(p instanceof EntityPlayerMP) || NET == null) return;
        NET.sendTo(new MsgFlash(), (EntityPlayerMP) p);
    }
}
