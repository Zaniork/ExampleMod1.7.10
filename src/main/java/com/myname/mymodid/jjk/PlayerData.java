package com.myname.mymodid.jjk;

import java.util.ArrayList;
import java.util.UUID;

import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.attributes.IAttributeInstance;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.ChatComponentText;
import net.minecraft.world.World;

/**
 * Progresso do jogador: energia amaldicoada, grau, cla, restricao, tecnicas
 * aprendidas, recargas, dominio, black flash, treino, missoes e estatisticas.
 * Os dados ficam no PlayerStore (save do mundo) e sao validados no servidor.
 */
public class PlayerData {

    private static final UUID SPEED_UUID = UUID.fromString("6b2b0e2e-3f7a-4c1e-9a15-1f0c9a2b7d01");
    private static final UUID HEALTH_UUID = UUID.fromString("6b2b0e2e-3f7a-4c1e-9a15-1f0c9a2b7d02");

    private EntityPlayer player;
    private AttributeModifier speedMod;
    private AttributeModifier healthMod;
    private double appliedSpeed = -999.0D;
    private double appliedHealth = -999.0D;

    public int energy;
    public int maxEnergy = 100;
    public int bonusEnergy;
    public int xp;
    public Grade grade = Grade.GRADE_4;
    public Clan clan = Clan.NONE;
    public Restriction restriction = Restriction.NONE;

    public String selected = "cursed_strike";
    public final ArrayList<String> unlocked = new ArrayList<String>();
    public final int[] cooldowns = new int[Math.max(1, Techniques.count())];

    public int domainCooldown;
    public int domainTicks;
    public String activeDomain = "";
    public String selectedDomain = "unlimited_void";

    public int blackFlashMastery = 20;
    public int blackFlashCount;
    public int combo;
    public int comboTicks;
    public int heavyWindow;
    public int exhaustion;
    public int overload;
    public int dodgeCooldown;
    public int blindfoldCooldown;

    public int tPhys;
    public int tControl;
    public int tCombat;
    public int tResist;
    public int tPerc;

    public int missionType = -1;
    public int missionProgress;
    public int missionTarget;
    public int missionReward;
    public int missionsDone;

    public int trainingType = -1;
    public int trainingTicks;
    public double trainX;
    public double trainY;
    public double trainZ;

    public int curseKills;
    public int playerKills;
    public int syncTimer;

    public PlayerData(EntityPlayer player) {
        this.player = player;
        applyDefaults();
    }

    /** Usado pelo PlayerStore ao ler o save. */
    public PlayerData() {
        this(null);
    }

    // ------------------------------------------------------------------ acesso

    public static PlayerData get(EntityPlayer p) {
        if (p == null) return null;
        if (p.worldObj == null || p.worldObj.isRemote) {
            PlayerData temp = new PlayerData(p);
            temp.maxEnergy = temp.calcMaxEnergy();
            if (temp.energy > temp.maxEnergy) temp.energy = temp.maxEnergy;
            return temp;
        }
        PlayerStore store = store();
        if (store == null) return new PlayerData(p);
        PlayerData d = store.getOrCreate(p.getUniqueID().toString());
        d.player = p;
        int calc = d.calcMaxEnergy();
        if (calc != d.maxEnergy) d.recalcMax();
        return d;
    }

    private static PlayerStore store() {
        MinecraftServer srv = MinecraftServer.getServer();
        if (srv == null) return null;
        World world = srv.worldServerForDimension(0);
        if (world == null) return null;
        return PlayerStore.get(world);
    }

    private void applyDefaults() {
        if (!unlocked.contains("cursed_strike")) unlocked.add("cursed_strike");
        maxEnergy = calcMaxEnergy();
        if (energy <= 0) energy = maxEnergy;
    }

    public void detach() {
        this.player = null;
    }

    // ------------------------------------------------------------------ persistencia

    public void saveNBTData(NBTTagCompound c) {
        c.setInteger("energy", energy);
        c.setInteger("maxEnergy", maxEnergy);
        c.setInteger("bonusEnergy", bonusEnergy);
        c.setInteger("xp", xp);
        c.setString("grade", grade.name());
        c.setString("clan", clan.name());
        c.setString("restriction", restriction.name());
        c.setString("selected", selected == null ? "" : selected);
        c.setString("domain", selectedDomain == null ? "" : selectedDomain);

        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < unlocked.size(); i++) {
            if (i > 0) sb.append(',');
            sb.append(unlocked.get(i));
        }
        c.setString("unlocked", sb.toString());

        for (int i = 0; i < cooldowns.length; i++) {
            c.setInteger("cd" + i, cooldowns[i]);
        }

        c.setInteger("domainCooldown", domainCooldown);
        c.setInteger("activeDomainTicks", domainTicks);
        c.setString("activeDomain", activeDomain == null ? "" : activeDomain);
        c.setInteger("blindfoldCooldown", blindfoldCooldown);
        c.setInteger("bfMastery", blackFlashMastery);
        c.setInteger("bfCount", blackFlashCount);
        c.setInteger("tPhys", tPhys);
        c.setInteger("tControl", tControl);
        c.setInteger("tCombat", tCombat);
        c.setInteger("tResist", tResist);
        c.setInteger("tPerc", tPerc);
        c.setInteger("missionType", missionType);
        c.setInteger("missionProgress", missionProgress);
        c.setInteger("missionTarget", missionTarget);
        c.setInteger("missionReward", missionReward);
        c.setInteger("missionsDone", missionsDone);
        c.setInteger("curseKills", curseKills);
        c.setInteger("playerKills", playerKills);
    }

    public void loadNBTData(NBTTagCompound c) {
        energy = c.getInteger("energy");
        maxEnergy = c.getInteger("maxEnergy");
        bonusEnergy = c.getInteger("bonusEnergy");
        xp = c.getInteger("xp");
        grade = Grade.byIndex(indexOfGrade(c.getString("grade")));
        clan = Clan.byName(c.getString("clan"));
        restriction = Restriction.byName(c.getString("restriction"));
        selected = c.getString("selected");
        selectedDomain = c.getString("domain");
        if (selectedDomain == null || selectedDomain.length() == 0) selectedDomain = "unlimited_void";

        unlocked.clear();
        String raw = c.getString("unlocked");
        if (raw != null && raw.length() > 0) {
            String[] parts = raw.split(",");
            for (int i = 0; i < parts.length; i++) {
                String s = parts[i].trim();
                if (s.length() > 0 && Techniques.indexOf(s) >= 0) unlocked.add(s);
            }
        }
        if (!unlocked.contains("cursed_strike")) unlocked.add("cursed_strike");

        for (int i = 0; i < cooldowns.length; i++) {
            cooldowns[i] = c.hasKey("cd" + i) ? c.getInteger("cd" + i) : 0;
        }

        domainCooldown = c.getInteger("domainCooldown");
        domainTicks = c.getInteger("activeDomainTicks");
        activeDomain = c.getString("activeDomain");
        blindfoldCooldown = c.getInteger("blindfoldCooldown");
        blackFlashMastery = Math.max(5, c.getInteger("bfMastery"));
        blackFlashCount = c.getInteger("bfCount");
        tPhys = c.getInteger("tPhys");
        tControl = c.getInteger("tControl");
        tCombat = c.getInteger("tCombat");
        tResist = c.getInteger("tResist");
        tPerc = c.getInteger("tPerc");
        missionType = c.getInteger("missionType");
        missionProgress = c.getInteger("missionProgress");
        missionTarget = c.getInteger("missionTarget");
        missionReward = c.getInteger("missionReward");
        missionsDone = c.getInteger("missionsDone");
        curseKills = c.getInteger("curseKills");
        playerKills = c.getInteger("playerKills");

        int calc = calcMaxEnergy();
        if (maxEnergy != calc) maxEnergy = calc;
        if (energy > maxEnergy) energy = maxEnergy;
        if (energy < 0) energy = 0;
    }

    private static int indexOfGrade(String name) {
        for (int i = 0; i < Grade.values().length; i++) {
            if (Grade.values()[i].name().equals(name)) return i;
        }
        return 0;
    }

    // ------------------------------------------------------------------ energia e atributos

    public int calcMaxEnergy() {
        if (restriction == Restriction.HEAVENLY) return 0;
        int base = 100 + grade.energyBonus + clan.energyBonus + tControl * 4 + bonusEnergy;
        base = (int) (base * restriction.energyMultiplier);
        return Math.max(10, base);
    }

    public void recalcMax() {
        int before = maxEnergy;
        maxEnergy = calcMaxEnergy();
        if (maxEnergy > before) energy += (maxEnergy - before);
        if (energy > maxEnergy) energy = maxEnergy;
        if (energy < 0) energy = 0;
        applyAttributes();
    }

    /** Depois de morrer/renascer os modificadores do jogador antigo se perdem. */
    public void resetAttributes() {
        speedMod = null;
        healthMod = null;
        appliedSpeed = -999.0D;
        appliedHealth = -999.0D;
    }

    public void applyAttributes() {
        if (player == null || player.worldObj == null || player.worldObj.isRemote) return;
        double speed = restriction.speedBonus + tPhys * 0.004D;
        double health = clan == Clan.ITADORI ? 4.0D : 0.0D;
        health += restriction == Restriction.HEAVENLY ? 4.0D : 0.0D;
        applyModifier(SharedMonsterAttributes.movementSpeed, true, "jjk.speed", speed);
        applyModifier(SharedMonsterAttributes.maxHealth, false, "jjk.health", health);
    }

    private void applyModifier(net.minecraft.entity.ai.attributes.IAttribute attr, boolean speed, String name,
            double value) {
        if (player == null) return;
        double applied = speed ? appliedSpeed : appliedHealth;
        if (applied == value) return;
        IAttributeInstance inst = player.getEntityAttribute(attr);
        if (inst == null) return;
        AttributeModifier old = speed ? speedMod : healthMod;
        if (old != null) inst.removeModifier(old);
        AttributeModifier mod = null;
        if (value != 0.0D) {
            mod = new AttributeModifier(speed ? SPEED_UUID : HEALTH_UUID, name, value, 2);
            inst.applyModifier(mod);
        }
        if (speed) {
            speedMod = mod;
            appliedSpeed = value;
        } else {
            healthMod = mod;
            appliedHealth = value;
        }
    }

    // ------------------------------------------------------------------ tecnicas

    public boolean knows(String id) {
        return id != null && unlocked.contains(id);
    }

    public void unlock(String id) {
        if (id == null || id.length() == 0) return;
        if (!unlocked.contains(id)) {
            unlocked.add(id);
            tell("Tecnica desbloqueada: " + Techniques.nameOf(id));
            sync();
        }
    }

    public int learnCost(Techniques.Def def) {
        return 30 + def.grade * 40;
    }

    public void addXp(int amount) {
        if (amount <= 0) return;
        xp += amount;
        Grade next = grade.next();
        if (next != grade && xp >= next.xpRequired) {
            grade = next;
            recalcMax();
            energy = maxEnergy;
            tell("Voce subiu para " + grade.display + "!");
            JJKNetwork.toast(player, "CLASSIFICACAO: " + grade.display, 0xFFFFD54F);
        }
    }

    public void setClan(Clan c) {
        clan = c;
        recalcMax();
        if (c.innate != null && c.innate.length() > 0) unlock(c.innate);
        if (c == Clan.ITADORI) unlock("divergent_fist");
    }

    // ------------------------------------------------------------------ utilidades

    public void tell(String msg) {
        if (player != null) player.addChatMessage(new ChatComponentText("[JJK] " + msg));
    }

    public void sync() {
        if (player != null) JJKNetwork.sync(player);
    }

    public void syncTo(EntityPlayerMP mp) {
        JJKNetwork.syncTo(this, mp);
    }

    public boolean isHeavenlyRestricted() {
        return restriction == Restriction.HEAVENLY;
    }
}
