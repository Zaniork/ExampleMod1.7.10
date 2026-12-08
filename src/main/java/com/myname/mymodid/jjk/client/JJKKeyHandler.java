package com.myname.mymodid.jjk.client;

import net.minecraft.client.Minecraft;

import org.lwjgl.input.Keyboard;

import com.myname.mymodid.jjk.JJKNetwork;

import cpw.mods.fml.client.registry.ClientRegistry;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.InputEvent;

/**
 * Atalhos do mod. O cliente apenas envia o pedido; o servidor valida tudo.
 * J = menu, K = usar tecnica, G = dominio, R = golpe pesado, V = esquiva,
 * H = trocar tecnica selecionada.
 */
public class JJKKeyHandler {

    public static final net.minecraft.client.settings.KeyBinding MENU =
            new net.minecraft.client.settings.KeyBinding("key.jjk.menu", Keyboard.KEY_J, "key.jjk");
    public static final net.minecraft.client.settings.KeyBinding TECHNIQUE =
            new net.minecraft.client.settings.KeyBinding("key.jjk.technique", Keyboard.KEY_K, "key.jjk");
    public static final net.minecraft.client.settings.KeyBinding DOMAIN =
            new net.minecraft.client.settings.KeyBinding("key.jjk.domain", Keyboard.KEY_G, "key.jjk");
    public static final net.minecraft.client.settings.KeyBinding HEAVY =
            new net.minecraft.client.settings.KeyBinding("key.jjk.heavy", Keyboard.KEY_R, "key.jjk");
    public static final net.minecraft.client.settings.KeyBinding DODGE =
            new net.minecraft.client.settings.KeyBinding("key.jjk.dodge", Keyboard.KEY_V, "key.jjk");
    public static final net.minecraft.client.settings.KeyBinding CYCLE =
            new net.minecraft.client.settings.KeyBinding("key.jjk.cycle", Keyboard.KEY_H, "key.jjk");

    public static void register() {
        ClientRegistry.registerKeyBinding(MENU);
        ClientRegistry.registerKeyBinding(TECHNIQUE);
        ClientRegistry.registerKeyBinding(DOMAIN);
        ClientRegistry.registerKeyBinding(HEAVY);
        ClientRegistry.registerKeyBinding(DODGE);
        ClientRegistry.registerKeyBinding(CYCLE);
    }

    @SubscribeEvent
    public void onKey(InputEvent.KeyInputEvent event) {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.thePlayer == null) return;

        if (MENU.getIsKeyPressed()) {
            if (mc.currentScreen == null) send(4, 0);
            return;
        }
        if (mc.currentScreen != null) return;

        if (TECHNIQUE.getIsKeyPressed()) {
            send(0, ClientData.selectedIndex);
        } else if (DOMAIN.getIsKeyPressed()) {
            send(1, ClientData.domainIndex);
        } else if (HEAVY.getIsKeyPressed()) {
            send(3, 0);
        } else if (DODGE.getIsKeyPressed()) {
            send(2, 0);
        } else if (CYCLE.getIsKeyPressed()) {
            send(5, 0);
        }
    }

    private void send(int action, int arg) {
        if (JJKNetwork.NET != null) {
            JJKNetwork.NET.sendToServer(new JJKNetwork.MsgUse(action, arg));
        }
    }
}
