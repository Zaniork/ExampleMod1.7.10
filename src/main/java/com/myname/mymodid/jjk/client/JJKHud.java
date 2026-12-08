package com.myname.mymodid.jjk.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.entity.player.EntityPlayer;

import com.myname.mymodid.jjk.Clan;
import com.myname.mymodid.jjk.Domains;
import com.myname.mymodid.jjk.Grade;
import com.myname.mymodid.jjk.Missions;
import com.myname.mymodid.jjk.Restriction;
import com.myname.mymodid.jjk.Techniques;
import com.myname.mymodid.jjk.Training;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.client.event.RenderGameOverlayEvent;

/**
 * HUD do mod, desenhado por codigo (sem texturas externas).
 */
public class JJKHud {

    @SubscribeEvent
    public void onRender(RenderGameOverlayEvent.Post event) {
        if (event.type != RenderGameOverlayEvent.ElementType.HOTBAR) return;
        Minecraft mc = Minecraft.getMinecraft();
        EntityPlayer p = mc.thePlayer;
        if (p == null || mc.gameSettings.showDebugInfo) return;

        ScaledResolution res = event.resolution;
        int sw = res.getScaledWidth();
        int sh = res.getScaledHeight();

        if (ClientData.flashTicks > 0) {
            int alpha = Math.min(160, ClientData.flashTicks * 14);
            JJKRender.rect(0, 0, sw, sh, (alpha << 24) | 0x330000);
        }

        int x = 8;
        int y = sh - 64;

        // painel
        JJKRender.rect(x - 2, y - 2, 166, 60, 0x90100018);
        JJKRender.border(x - 2, y - 2, 166, 60, 0xFF6A1B9A);

        // energia
        int max = Math.max(1, ClientData.maxEnergy);
        int fill = ClientData.maxEnergy <= 0 ? 0 : (int) (140.0F * Math.min(1.0F, (float) ClientData.energy / (float) max));
        JJKRender.rect(x, y, 140, 7, 0xFF1A0033);
        int energyColor = ClientData.energy <= 0 ? 0xFFFF1744 : (ClientData.energy < max / 4 ? 0xFFFFB300 : 0xFF7C4DFF);
        JJKRender.rect(x, y, fill, 7, energyColor);
        JJKRender.border(x, y, 140, 7, 0xFF9575CD);
        JJKRender.text("Energia " + ClientData.energy + "/" + ClientData.maxEnergy, x + 2, y + 9, 0xFFE1BEE7);

        Grade grade = Grade.byIndex(ClientData.grade);
        JJKRender.text(grade.display, x + 2, y + 20, grade.color);
        JJKRender.text("BF " + ClientData.mastery + "%", x + 108, y + 20, 0xFFFF8A80);

        Techniques.Def def = Techniques.get(ClientData.selectedIndex);
        String tech = def == null ? "-" : def.name;
        int cool = ClientData.selectedCooldown;
        String coolTxt = cool > 0 ? " (" + (int) Math.ceil(cool / 20.0D) + "s)" : "";
        JJKRender.text(tech + coolTxt, x + 2, y + 31, cool > 0 ? 0xFF9E9E9E : 0xFFB388FF);

        Domains.Def domain = Domains.get(ClientData.domainIndex);
        if (ClientData.domainTicks > 0 && domain != null) {
            JJKRender.text("DOMINIO: " + domain.name + " " + (ClientData.domainTicks / 20) + "s", x + 2, y + 42,
                    0xFFFF5252);
        } else if (ClientData.domainCooldown > 0 && domain != null) {
            JJKRender.text("Dominio " + (ClientData.domainCooldown / 20) + "s", x + 2, y + 42, 0xFF9E9E9E);
        } else {
            JJKRender.text("Dominio pronto", x + 2, y + 42, 0xFF69F0AE);
        }

        // combo, missao, treino e classes
        int lineY = y + 51;
        if (ClientData.combo > 1) {
            JJKRender.text("Combo x" + ClientData.combo, x + 100, lineY, 0xFFFFD54F);
        }
        Clan clan = Clan.values()[Math.max(0, Math.min(Clan.values().length - 1, ClientData.clan))];
        Restriction restriction = Restriction.values()[Math.max(0,
                Math.min(Restriction.values().length - 1, ClientData.restriction))];
        if (restriction != Restriction.NONE) {
            JJKRender.text(restriction.display, x + 2, lineY, 0xFFFFAB40);
        } else {
            JJKRender.text(clan.display, x + 2, lineY, 0xFFB39DDB);
        }

        int right = sw - 8;
        if (ClientData.missionType >= 0) {
            String name = Missions.name(ClientData.missionType);
            String progress = ClientData.missionProgress + "/" + ClientData.missionTarget;
            int w = JJKRender.width(name + " " + progress) + 6;
            JJKRender.rect(right - w, 8, w, 12, 0x90100018);
            JJKRender.text(name + " " + progress, right - w + 3, 10, 0xFF80D8FF);
        }
        if (ClientData.trainingType >= 0) {
            int dur = Math.max(1, ClientData.trainingDuration);
            int w = 120;
            int bx = right - w;
            int by = 24;
            JJKRender.rect(bx, by, w, 12, 0x90100018);
            JJKRender.rect(bx + 1, by + 1, (int) ((w - 2) * Math.min(1.0F, (float) ClientData.trainingTicks / dur)), 10,
                    0xFF18FFFF);
            JJKRender.text(Training.NAMES[Math.min(Training.NAMES.length - 1, ClientData.trainingType)], bx + 3, by + 2,
                    0xFF001018);
        }
        if (ClientData.toastTicks > 0 && ClientData.toast.length() > 0) {
            int w = JJKRender.width(ClientData.toast) + 10;
            JJKRender.rect(sw / 2 - w / 2, sh / 3, w, 16, 0xC0100018);
            JJKRender.text(ClientData.toast, sw / 2 - w / 2 + 5, sh / 3 + 4, ClientData.toastColor);
        }
    }
}
