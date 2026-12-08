package com.myname.mymodid.jjk.client;

import net.minecraft.client.Minecraft;
import net.minecraft.util.ChatComponentText;
import net.minecraft.world.World;
import net.minecraftforge.common.MinecraftForge;

import com.myname.mymodid.jjk.CommonProxy;
import com.myname.mymodid.jjk.JJKFx;
import com.myname.mymodid.jjk.JJKNetwork;
import com.myname.mymodid.jjk.entity.EntityCurse;
import com.myname.mymodid.jjk.entity.EntitySorcerer;

import cpw.mods.fml.client.registry.RenderingRegistry;
import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;

/**
 * Lado cliente do mod: renderizadores, HUD, teclas e fila de pacotes.
 */
public class ClientProxy extends CommonProxy {

    @Override
    public void init() {
        MinecraftForge.EVENT_BUS.register(new JJKHud());
        FMLCommonHandler.instance().bus().register(new JJKKeyHandler());
        FMLCommonHandler.instance().bus().register(new ClientTicker());
        JJKKeyHandler.register();

        RenderingRegistry.registerEntityRenderingHandler(EntityCurse.class, new RenderCurse());
        RenderingRegistry.registerEntityRenderingHandler(EntitySorcerer.class, new RenderSorcerer());
    }

    @Override
    public void handleSync(JJKNetwork.MsgSync m) {
        ClientData.apply(m);
    }

    @Override
    public void handleFx(JJKNetwork.MsgFx m) {
        Minecraft mc = Minecraft.getMinecraft();
        World w = mc.theWorld;
        if (w == null) return;
        JJKFx.clientFx(w, m.kind, m.x, m.y, m.z, m.a, m.b, m.count);
        if (m.sound != null && m.sound.length() > 0) {
            w.playSound(m.x, m.y, m.z, m.sound, 1.0F, 1.0F, false);
        }
    }

    @Override
    public void handleToast(JJKNetwork.MsgToast m) {
        ClientData.toast = m.text;
        ClientData.toastColor = m.color;
        ClientData.toastTicks = 110;
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.thePlayer != null) {
            mc.thePlayer.addChatMessage(new ChatComponentText("[JJK] " + m.text));
        }
    }

    @Override
    public void openMenu() {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.currentScreen == null) {
            mc.displayGuiScreen(new GuiCharacterMenu());
        }
    }

    @Override
    public void flash() {
        ClientData.flashTicks = 12;
    }

    /** Drena os pacotes na thread do cliente. */
    public static class ClientTicker {
        @SubscribeEvent
        public void tick(TickEvent.ClientTickEvent event) {
            if (event.phase != TickEvent.Phase.END) return;
            Runnable r;
            while ((r = JJKNetwork.CLIENT_TASKS.poll()) != null) {
                try {
                    r.run();
                } catch (Throwable t) {
                    t.printStackTrace();
                }
            }
            if (ClientData.flashTicks > 0) ClientData.flashTicks--;
            if (ClientData.toastTicks > 0) ClientData.toastTicks--;
        }
    }
}
