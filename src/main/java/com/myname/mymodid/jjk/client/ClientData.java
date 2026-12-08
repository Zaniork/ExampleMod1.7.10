package com.myname.mymodid.jjk.client;

import com.myname.mymodid.jjk.JJKNetwork;

/**
 * Dados que o servidor manda para o cliente (HUD, GUI e feedback).
 */
public final class ClientData {

    public static int energy;
    public static int maxEnergy = 100;
    public static int xp;
    public static int grade;
    public static int clan;
    public static int restriction;
    public static int selectedIndex;
    public static int unlockedCount;
    public static int selectedCooldown;
    public static int domainIndex;
    public static int domainCooldown;
    public static int domainTicks;
    public static int mastery = 20;
    public static int combo;
    public static int missionType = -1;
    public static int missionProgress;
    public static int missionTarget;
    public static int missionReward;
    public static int trainingType = -1;
    public static int trainingTicks;
    public static int trainingDuration;
    public static int tPhys;
    public static int tControl;
    public static int tCombat;
    public static int tResist;
    public static int tPerc;
    public static int curseKills;
    public static int missionsDone;
    public static int blackFlashCount;
    public static String unlocked = "";

    public static int flashTicks;
    public static int toastTicks;
    public static String toast = "";
    public static int toastColor = 0xFFFFFFFF;

    private ClientData() {
    }

    public static void apply(JJKNetwork.MsgSync m) {
        energy = m.energy;
        maxEnergy = m.maxEnergy;
        xp = m.xp;
        grade = m.grade;
        clan = m.clan;
        restriction = m.restriction;
        selectedIndex = m.selectedIndex;
        unlockedCount = m.unlockedCount;
        selectedCooldown = m.selectedCooldown;
        domainIndex = m.domainIndex;
        domainCooldown = m.domainCooldown;
        domainTicks = m.domainTicks;
        mastery = m.mastery;
        combo = m.combo;
        missionType = m.missionType;
        missionProgress = m.missionProgress;
        missionTarget = m.missionTarget;
        missionReward = m.missionReward;
        trainingType = m.trainingType;
        trainingTicks = m.trainingTicks;
        trainingDuration = m.trainingDuration;
        tPhys = m.tPhys;
        tControl = m.tControl;
        tCombat = m.tCombat;
        tResist = m.tResist;
        tPerc = m.tPerc;
        curseKills = m.curseKills;
        missionsDone = m.missionsDone;
        blackFlashCount = m.blackFlashCount;
        unlocked = m.unlocked == null ? "" : m.unlocked;
    }

    public static boolean knows(String id) {
        if (id == null || unlocked == null || unlocked.length() == 0) return false;
        String[] parts = unlocked.split(",");
        for (int i = 0; i < parts.length; i++) {
            if (parts[i].trim().equals(id)) return true;
        }
        return false;
    }

    public static void reset() {
        energy = 0;
        maxEnergy = 100;
        xp = 0;
        grade = 0;
        clan = 0;
        restriction = 0;
        unlocked = "";
    }
}
