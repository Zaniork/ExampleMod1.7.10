package com.myname.mymodid.jjk.client;

import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;

import com.myname.mymodid.jjk.Clan;
import com.myname.mymodid.jjk.Domains;
import com.myname.mymodid.jjk.Grade;
import com.myname.mymodid.jjk.JJKNetwork;
import com.myname.mymodid.jjk.Missions;
import com.myname.mymodid.jjk.Restriction;
import com.myname.mymodid.jjk.Techniques;
import com.myname.mymodid.jjk.Training;

/**
 * Menu do feiticeiro: personagem, tecnicas, dominios, missoes, treino e cla.
 * Somente le os dados sincronizados; cada acao vai para o servidor.
 */
public class GuiCharacterMenu extends GuiScreen {

    private static final int W = 380;
    private static final int H = 232;
    private static final String[] TABS = {"Perfil", "Tecnicas", "Dominios", "Missoes", "Treino", "Cla"};

    private int tab;
    private int page;
    private int left;
    private int top;
    private final int[] rowIndex = new int[8];

    @Override
    public void initGui() {
        this.buttonList.clear();
        this.left = (this.width - W) / 2;
        this.top = (this.height - H) / 2;

        for (int i = 0; i < TABS.length; i++) {
            this.buttonList.add(new GuiButton(200 + i, left + 5 + i * 62, top + 6, 58, 16, TABS[i]));
        }

        if (tab == 1) {
            initTechniques();
        } else if (tab == 2) {
            initDomains();
        } else if (tab == 3) {
            this.buttonList.add(new GuiButton(300, left + 10, top + 60, 150, 20, "Nova missao"));
            this.buttonList.add(new GuiButton(301, left + 10, top + 86, 150, 20, "Abandonar missao"));
        } else if (tab == 4) {
            for (int i = 0; i < Training.NAMES.length; i++) {
                int cx = left + 10 + (i % 2) * 180;
                int cy = top + 60 + (i / 2) * 24;
                this.buttonList.add(new GuiButton(310 + i, cx, cy, 170, 20, Training.NAMES[i]));
            }
        } else if (tab == 5) {
            Clan[] clans = Clan.values();
            int n = 0;
            for (int i = 0; i < clans.length; i++) {
                if (clans[i] == Clan.NONE) continue;
                int cx = left + 10 + (n % 2) * 180;
                int cy = top + 40 + (n / 2) * 22;
                this.buttonList.add(new GuiButton(320 + i, cx, cy, 170, 20, clans[i].display));
                n++;
            }
        }
    }

    private void initTechniques() {
        for (int i = 0; i < 6; i++) {
            rowIndex[i] = -1;
        }
        int start = page * 6;
        for (int i = 0; i < 6; i++) {
            int idx = start + i;
            Techniques.Def def = Techniques.get(idx);
            if (def == null) break;
            rowIndex[i] = idx;
            String prefix = ClientData.knows(def.id) ? "Usar: " : "Aprender: ";
            String label = prefix + def.name;
            if (JJKRender.width(label) > 158) {
                while (JJKRender.width(label + "..") > 158 && label.length() > 6) {
                    label = label.substring(0, label.length() - 1);
                }
                label = label + "..";
            }
            this.buttonList.add(new GuiButton(100 + i, left + 10, top + 40 + i * 24, 170, 20, label));
        }
        if (page > 0) this.buttonList.add(new GuiButton(190, left + 190, top + H - 28, 40, 20, "<"));
        if (start + 6 < Techniques.count()) {
            this.buttonList.add(new GuiButton(191, left + 236, top + H - 28, 40, 20, ">"));
        }
    }

    private void initDomains() {
        for (int i = 0; i < 8; i++) {
            rowIndex[i] = -1;
        }
        for (int i = 0; i < Domains.ALL.size(); i++) {
            Domains.Def def = Domains.ALL.get(i);
            rowIndex[i] = i;
            String label = def.name;
            if (JJKRender.width(label) > 168) {
                label = label.substring(0, 12) + "..";
            }
            this.buttonList.add(new GuiButton(120 + i, left + 10, top + 40 + i * 24, 180, 20, label));
        }
    }

    @Override
    protected void actionPerformed(GuiButton button) {
        if (button.id >= 200 && button.id < 200 + TABS.length) {
            tab = button.id - 200;
            page = 0;
            initGui();
            return;
        }
        if (button.id == 190) {
            if (page > 0) page--;
            initGui();
            return;
        }
        if (button.id == 191) {
            page++;
            initGui();
            return;
        }
        if (button.id >= 100 && button.id < 108) {
            int idx = rowIndex[button.id - 100];
            Techniques.Def def = Techniques.get(idx);
            if (def == null) return;
            if (ClientData.knows(def.id)) {
                send(1, idx);
            } else {
                send(0, idx);
            }
            return;
        }
        if (button.id >= 120 && button.id < 128) {
            int idx = rowIndex[button.id - 120];
            if (idx >= 0) send(7, idx);
            return;
        }
        if (button.id == 300) {
            send(3, 0);
            return;
        }
        if (button.id == 301) {
            send(4, 0);
            return;
        }
        if (button.id >= 310 && button.id < 310 + Training.NAMES.length) {
            send(2, button.id - 310);
            return;
        }
        if (button.id >= 320 && button.id < 320 + Clan.values().length) {
            send(8, button.id - 320);
            return;
        }
    }

    private void send(int action, int arg) {
        if (JJKNetwork.NET != null) {
            JJKNetwork.NET.sendToServer(new JJKNetwork.MsgAction(action, arg));
        }
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        JJKRender.rect(left, top, W, H, 0xE812001C);
        JJKRender.border(left, top, W, H, 0xFF8E24AA);
        JJKRender.text("JUJUTSU KAISEN", left + 8, top + H - 18, 0xFFB388FF);
        JJKRender.text("Grau: " + Grade.byIndex(ClientData.grade).display + "   XP: " + ClientData.xp, left + 200,
                top + H - 18, 0xFFCE93D8);

        int bx = left + 200;
        int by = top + 10;
        JJKRender.rect(bx, by, 170, 9, 0xFF1A0033);
        int fill = ClientData.maxEnergy <= 0 ? 0
                : (int) (168.0F * Math.min(1.0F, (float) ClientData.energy / (float) ClientData.maxEnergy));
        JJKRender.rect(bx, by, fill, 9, 0xFF7C4DFF);
        JJKRender.border(bx, by, 170, 9, 0xFF9575CD);
        JJKRender.text(ClientData.energy + "/" + ClientData.maxEnergy + " energia", bx, by + 12, 0xFFE1BEE7);

        if (tab == 0) {
            drawProfile();
        } else if (tab == 1) {
            drawTechniques();
        } else if (tab == 2) {
            drawDomains();
        } else if (tab == 3) {
            drawMissions();
        } else if (tab == 4) {
            drawTraining();
        } else {
            drawClans();
        }

        super.drawScreen(mouseX, mouseY, partialTicks);
    }

    private void drawProfile() {
        int x = left + 10;
        int y = top + 40;
        Clan clan = Clan.values()[Math.max(0, Math.min(Clan.values().length - 1, ClientData.clan))];
        Restriction r = Restriction.values()[Math.max(0,
                Math.min(Restriction.values().length - 1, ClientData.restriction))];
        JJKRender.text("Cla: " + clan.display, x, y, 0xFFB39DDB);
        JJKRender.text(clan.desc, x, y + 11, 0xFF9E9E9E);
        JJKRender.text("Restricao: " + r.display, x, y + 26, 0xFFFFAB40);
        JJKRender.text(r.desc, x, y + 37, 0xFF9E9E9E);
        JJKRender.text("Black Flash: " + ClientData.blackFlashCount + " (mestria " + ClientData.mastery + "%)", x,
                y + 54, 0xFFFF8A80);
        JJKRender.text("Abates: " + ClientData.curseKills + "   Missoes: " + ClientData.missionsDone, x, y + 65,
                0xFF80CBC4);
        JJKRender.text("Treinos  fis " + ClientData.tPhys + "  ctrl " + ClientData.tControl, x, y + 80, 0xFFB0BEC5);
        JJKRender.text("comb " + ClientData.tCombat + "  res " + ClientData.tResist + "  per " + ClientData.tPerc, x,
                y + 91, 0xFFB0BEC5);
        JJKRender.text("Pontos de atributo treinando no menu Treino.", x, y + 108, 0xFF9E9E9E);
    }

    private void drawTechniques() {
        int x = left + 190;
        int y = top + 40;
        int start = page * 6;
        for (int i = 0; i < 6; i++) {
            Techniques.Def def = Techniques.get(start + i);
            if (def == null) break;
            int color = ClientData.knows(def.id) ? 0xFF69F0AE : (ClientData.grade >= def.grade ? 0xFFFFD54F : 0xFFFF5252);
            JJKRender.text(Grade.byIndex(def.grade).display + "  " + def.cost + " energia  cd "
                    + (def.cooldown / 20) + "s", x, y + i * 24, color);
            JJKRender.text(def.category, x + 4, y + i * 24 + 10, 0xFF9E9E9E);
        }
        JJKRender.text("Aprender custa XP. Usar gasta energia e respeita a recarga.", left + 10, top + H - 46,
                0xFFB0BEC5);
    }

    private void drawDomains() {
        int x = left + 200;
        int y = top + 40;
        Domains.Def selected = Domains.get(ClientData.domainIndex);
        for (int i = 0; i < Domains.ALL.size(); i++) {
            Domains.Def def = Domains.ALL.get(i);
            int color = ClientData.grade >= def.grade ? 0xFFFFD54F : 0xFFFF5252;
            JJKRender.text(Grade.byIndex(def.grade).display + "  " + (def.cost) + " energia", x, y + i * 24, color);
        }
        if (selected != null) {
            JJKRender.text("Barreira: raio " + selected.radius + "  duracao " + (selected.duration / 20) + "s",
                    left + 10, top + H - 62, 0xFF80D8FF);
            JJKRender.text(selected.ruleText, left + 10, top + H - 50, 0xFFFFCC80);
        }
        JJKRender.text("Clique para expandir. Requer grau e recarga livre.", left + 10, top + H - 36, 0xFFB0BEC5);
    }

    private void drawMissions() {
        int x = left + 10;
        int y = top + 42;
        if (ClientData.missionType < 0) {
            JJKRender.text("Nenhuma missao ativa.", x, y, 0xFF80D8FF);
        } else {
            JJKRender.text(Missions.name(ClientData.missionType), x, y, 0xFF80D8FF);
            JJKRender.text(Missions.describe(ClientData.missionType), x, y + 12, 0xFFB0BEC5);
            JJKRender.text("Progresso: " + ClientData.missionProgress + "/" + ClientData.missionTarget, x, y + 24,
                    0xFFFFD54F);
            JJKRender.text("Recompensa: " + ClientData.missionReward + " XP + 5 energia maxima", x, y + 36,
                    0xFF69F0AE);
        }
        JJKRender.text("Missoes contam abates, tempo, coleta e treinos no servidor.", x, top + H - 46, 0xFF9E9E9E);
    }

    private void drawTraining() {
        int x = left + 10;
        int y = top + 42;
        if (ClientData.trainingType >= 0) {
            JJKRender.text("Treinando: " + Training.NAMES[ClientData.trainingType] + "  "
                    + (ClientData.trainingTicks / 20) + "/" + (ClientData.trainingDuration / 20) + "s", x, y,
                    0xFF18FFFF);
        } else {
            JJKRender.text("Escolha um treino. Fique parado e evite dano.", x, y, 0xFF80D8FF);
            JJKRender.text(Training.DESCS[0], x, y + 12, 0xFF9E9E9E);
            JJKRender.text(Training.DESCS[1], x, y + 23, 0xFF9E9E9E);
        }
        JJKRender.text("Treinos sao interrompidos por dano ou movimento.", x, top + H - 46, 0xFF9E9E9E);
    }

    private void drawClans() {
        int x = left + 200;
        int y = top + 40;
        Clan[] clans = Clan.values();
        for (int i = 0; i < clans.length; i++) {
            if (clans[i] == Clan.NONE) continue;
            int row = i;
            JJKRender.text(clans[i].innate.length() > 0 ? "Inata: " + Techniques.nameOf(clans[i].innate) : "",
                    x, y + row * 22, 0xFF9E9E9E);
        }
        JJKRender.text("Cla: " + Clan.values()[Math.max(0,
                Math.min(Clan.values().length - 1, ClientData.clan))].display, left + 10, top + 42, 0xFFB39DDB);
        JJKRender.text("Escolha apenas uma vez (administradores podem trocar).", left + 10, top + H - 46, 0xFF9E9E9E);
    }

    @Override
    public boolean doesGuiPauseGame() {
        return false;
    }
}
