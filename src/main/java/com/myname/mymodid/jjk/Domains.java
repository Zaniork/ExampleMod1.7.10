package com.myname.mymodid.jjk;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.DamageSource;
import net.minecraft.world.World;

import com.myname.mymodid.jjk.entity.EntityCurse;

/**
 * Expansao de dominio: barreira, ambiente, regra garantida, duracao e recarga.
 * As regras valem de verdade dentro da area e sao aplicadas pelo servidor.
 */
public final class Domains {

    public enum Rule {
        VOID, SHRINE, GARDEN, TRANSFIG, INFERNO, LOVE
    }

    public static final class Def {
        public final String id;
        public final String name;
        public final String desc;
        public final String ruleText;
        public final int grade;
        public final int cost;
        public final int cooldown;
        public final int radius;
        public final int duration;
        public final float damage;
        public final Rule rule;
        public final String clan;

        public Def(String id, String name, int grade, int cost, int cooldown, int radius, int duration, float damage,
                Rule rule, String clan, String desc, String ruleText) {
            this.id = id;
            this.name = name;
            this.grade = grade;
            this.cost = cost;
            this.cooldown = cooldown;
            this.radius = radius;
            this.duration = duration;
            this.damage = damage;
            this.rule = rule;
            this.clan = clan;
            this.desc = desc;
            this.ruleText = ruleText;
        }
    }

    public static final ArrayList<Def> ALL = new ArrayList<Def>();
    private static final ArrayList<Active> ACTIVE = new ArrayList<Active>();

    static {
        ALL.add(new Def("unlimited_void", "Vazio Infinito", Grade.SEMI_SPECIAL.ordinal(), 180, 1200, 22, 200, 0.0F,
                Rule.VOID, "GOJO", "O dominio de Satoru Gojo. Informacao infinita paralisa a mente.",
                "Todos dentro recebem lentidao extrema, cegueira e nao conseguem agir."));
        ALL.add(new Def("malevolent_shrine", "Santuario Malevolente", Grade.SPECIAL.ordinal(), 200, 1200, 24, 240, 6.0F,
                Rule.SHRINE, "", "O dominio de Ryomen Sukuna. Cortes garantidos, sem defesa possivel.",
                "Cortes amaldicoados atingem todos os inimigos a cada segundo."));
        ALL.add(new Def("chimera_shadow_garden", "Jardim de Sombras Quimerico", Grade.GRADE_2.ordinal(), 150, 900, 20,
                200, 2.0F, Rule.GARDEN, "ZENIN", "O dominio de Megumi Fushiguro, cheio de sombras vivas.",
                "Sombras caninas surgem e atacam; inimigos ficam lentos."));
        ALL.add(new Def("self_embodiment", "Autoencarnacao da Perfeicao", Grade.GRADE_1.ordinal(), 150, 900, 14, 180,
                4.0F, Rule.TRANSFIG, "", "O dominio de Mahito, onde a alma pode ser remodelada.",
                "Inimigos sofrem dano de alma, fraqueza e definhamento."));
        ALL.add(new Def("iron_mountain", "Caixao da Montanha de Ferro", Grade.GRADE_1.ordinal(), 140, 900, 16, 200,
                4.0F, Rule.INFERNO, "", "O dominio de Jogo, um vulcanico fechado.",
                "Inimigos queimam e sofrem dano continuo de fogo."));
        ALL.add(new Def("authentic_love", "Amor Mutuo Autentico", Grade.SPECIAL.ordinal(), 180, 1200, 22, 200, 4.0F,
                Rule.LOVE, "OKKOTSU", "O dominio de Yuta Okkotsu, onde as regras sao compartilhadas.",
                "O dono se regenera e os inimigos sao confundidos e feridos."));
    }

    public static final class Active {
        public EntityPlayerMP owner;
        public World world;
        public Def def;
        public String ownerName;
        public double x;
        public double y;
        public double z;
        public int ticks;
        public int counter;
    }

    private Domains() {
    }

    public static int indexOf(String id) {
        for (int i = 0; i < ALL.size(); i++) {
            if (ALL.get(i).id.equals(id)) return i;
        }
        return -1;
    }

    public static Def get(int i) {
        return i >= 0 && i < ALL.size() ? ALL.get(i) : null;
    }

    public static Def byId(String id) {
        int i = indexOf(id);
        return i < 0 ? null : ALL.get(i);
    }

    public static List<Def> available(PlayerData d) {
        ArrayList<Def> out = new ArrayList<Def>();
        for (int i = 0; i < ALL.size(); i++) {
            Def def = ALL.get(i);
            if (d.grade.ordinal() < def.grade) continue;
            if (def.clan.length() > 0 && !def.clan.equals(d.clan.name()) && d.grade.ordinal() < Grade.SPECIAL.ordinal()) {
                continue;
            }
            out.add(def);
        }
        return out;
    }

    public static Active find(EntityPlayer p) {
        for (int i = 0; i < ACTIVE.size(); i++) {
            Active a = ACTIVE.get(i);
            if (a.owner == p) return a;
        }
        return null;
    }

    public static boolean activate(EntityPlayer p, PlayerData d, int index) {
        if (p.worldObj.isRemote) return false;
        Def def = get(index);
        if (def == null) return false;
        if (find(p) != null) {
            d.tell("Voce ja esta mantendo um dominio.");
            return false;
        }
        if (d.grade.ordinal() < def.grade) {
            d.tell("Requer " + Grade.byIndex(def.grade).display + " para expandir " + def.name + ".");
            return false;
        }
        if (def.clan.length() > 0 && !def.clan.equals(d.clan.name()) && d.grade.ordinal() < Grade.SPECIAL.ordinal()) {
            d.tell("Esse dominio pertence ao cla " + def.clan + ".");
            return false;
        }
        if (d.domainCooldown > 0) {
            d.tell("Expansao de dominio em recarga (" + (d.domainCooldown / 20) + "s).");
            return false;
        }
        if (d.exhaustion > 0) {
            d.tell("Energia exausta: nao e possivel formar a barreira.");
            return false;
        }
        int cost = CursedEnergy.cost(d, def.cost);
        if (!CursedEnergy.spend(p, d, cost)) return false;

        Active a = new Active();
        a.owner = (EntityPlayerMP) p;
        a.world = p.worldObj;
        a.def = def;
        a.ownerName = p.getCommandSenderName();
        a.x = p.posX;
        a.y = p.posY;
        a.z = p.posZ;
        a.ticks = def.duration;
        ACTIVE.add(a);

        d.selectedDomain = def.id;
        d.activeDomain = def.id;
        d.domainTicks = def.duration;
        d.domainCooldown = def.cooldown;
        d.sync();

        broadcast(p, def);
        JJKFx.server(p.worldObj, JJKFx.FX_DOMAIN_START, a.x, a.y + 1.0D, a.z, def.radius, 0, 0,
                "mob.wither.spawn");
        JJKFx.server(p.worldObj, JJKFx.FX_GRADE_UP, p.posX, p.posY + 1.0D, p.posZ, 0, 0, 30, "random.explode");
        return true;
    }

    private static void broadcast(EntityPlayer p, Def def) {
        List<EntityPlayer> players = p.worldObj.playerEntities;
        for (int i = 0; i < players.size(); i++) {
            EntityPlayer o = players.get(i);
            if (o.getDistanceSqToEntity(p) > (double) (def.radius * def.radius * 4)) continue;
            o.addChatMessage(new ChatComponentText("[JJK] " + p.getCommandSenderName()
                    + " expandiu seu dominio: " + def.name));
        }
    }

    public static void stop(EntityPlayer p, PlayerData d) {
        Active a = find(p);
        if (a != null) ACTIVE.remove(a);
        if (d != null) {
            d.activeDomain = "";
            d.domainTicks = 0;
            d.domainCooldown = Math.max(d.domainCooldown, 40);
        }
        if (a != null && a.world != null) {
            JJKFx.server(a.world, JJKFx.FX_DOMAIN_END, a.x, a.y + 1.0D, a.z, a.def.radius, 0, 0, "random.fizz");
            broadcastStop(a);
        }
        if (p != null && d != null) d.sync();
    }

    private static void broadcastStop(Active a) {
        if (a.world == null) return;
        for (int i = 0; i < a.world.playerEntities.size(); i++) {
            EntityPlayer o = (EntityPlayer) a.world.playerEntities.get(i);
            if (o.getDistanceSq(a.x, a.y, a.z) > 4096.0D) continue;
            o.addChatMessage(new ChatComponentText("[JJK] O dominio " + a.def.name + " se desfez."));
        }
    }

    public static void tick(MinecraftServer srv) {
        if (ACTIVE.isEmpty()) return;
        ArrayList<Active> copy = new ArrayList<Active>(ACTIVE);
        for (int i = 0; i < copy.size(); i++) {
            Active a = copy.get(i);
            if (a.owner == null || a.owner.isDead || !a.owner.isEntityAlive()) {
                ACTIVE.remove(a);
                if (a.owner != null) {
                    PlayerData d = PlayerData.get(a.owner);
                    d.activeDomain = "";
                    d.domainTicks = 0;
                }
                continue;
            }
            if (a.world == null || a.world != a.owner.worldObj) {
                ACTIVE.remove(a);
                continue;
            }
            a.ticks--;
            a.counter++;
            PlayerData ownerData = PlayerData.get(a.owner);
            if (ownerData != null) ownerData.domainTicks = Math.max(0, a.ticks);

            if (a.ticks <= 0) {
                ACTIVE.remove(a);
                JJKFx.server(a.world, JJKFx.FX_DOMAIN_END, a.x, a.y + 1.0D, a.z, a.def.radius, 0, 0,
                        "random.fizz");
                broadcastStop(a);
                if (ownerData != null) {
                    ownerData.activeDomain = "";
                    ownerData.domainTicks = 0;
                    ownerData.sync();
                }
                continue;
            }

            if (a.counter % 20 == 0) {
                applyRule(a);
                JJKFx.server(a.world, JJKFx.FX_DOMAIN_TICK, a.x, a.y + 1.0D, a.z, a.def.radius, 0, 0, "");
            }
        }
    }

    private static void applyRule(Active a) {
        World w = a.world;
        List<EntityLivingBase> list = w.getEntitiesWithinAABB(EntityLivingBase.class, a.owner.boundingBox.expand(
                a.def.radius + 4.0D, a.def.radius + 6.0D, a.def.radius + 4.0D));
        boolean spawned = false;
        for (int i = 0; i < list.size(); i++) {
            EntityLivingBase e = list.get(i);
            if (e == a.owner || e.isDead) continue;
            double dx = e.posX - a.x;
            double dy = e.posY - a.y;
            double dz = e.posZ - a.z;
            if (dx * dx + dy * dy + dz * dz > (double) (a.def.radius * a.def.radius)) continue;
            if (!Techniques.canHit(a.owner, e)) continue;

            switch (a.def.rule) {
                case VOID:
                    e.addPotionEffect(new PotionEffect(Potion.moveSlowdown.id, 60, 6));
                    e.addPotionEffect(new PotionEffect(Potion.blindness.id, 60, 0));
                    e.addPotionEffect(new PotionEffect(Potion.digSlowdown.id, 60, 3));
                    break;
                case SHRINE:
                    e.attackEntityFrom(DamageSource.magic, a.def.damage + a.def.damage * 0.2F);
                    e.addPotionEffect(new PotionEffect(Potion.moveSlowdown.id, 40, 1));
                    JJKFx.server(w, JJKFx.FX_SLASH, e.posX, e.posY + 1.0D, e.posZ, 0.5D, 0.5D, 8, "");
                    break;
                case GARDEN:
                    e.addPotionEffect(new PotionEffect(Potion.moveSlowdown.id, 60, 1));
                    if (!spawned && a.counter % 100 == 0) {
                        EntityCurse c = JJKEntities.spawn(w, a.x + (w.rand.nextDouble() - 0.5D) * 4.0D, a.y,
                                a.z + (w.rand.nextDouble() - 0.5D) * 4.0D, 1, true, a.ownerName);
                        if (c != null) c.setCustomNameTag("Sombra de " + a.ownerName);
                        spawned = true;
                    }
                    break;
                case TRANSFIG:
                    e.attackEntityFrom(DamageSource.magic, a.def.damage);
                    e.addPotionEffect(new PotionEffect(Potion.weakness.id, 80, 1));
                    e.addPotionEffect(new PotionEffect(Potion.wither.id, 60, 0));
                    break;
                case INFERNO:
                    e.setFire(4);
                    e.attackEntityFrom(DamageSource.magic, a.def.damage);
                    break;
                case LOVE:
                    e.attackEntityFrom(DamageSource.magic, a.def.damage);
                    e.addPotionEffect(new PotionEffect(Potion.confusion.id, 80, 0));
                    break;
                default:
                    break;
            }
        }

        PlayerData d = PlayerData.get(a.owner);
        if (d != null) {
            switch (a.def.rule) {
                case VOID:
                    a.owner.addPotionEffect(new PotionEffect(Potion.moveSpeed.id, 60, 1));
                    a.owner.addPotionEffect(new PotionEffect(Potion.resistance.id, 60, 1));
                    break;
                case LOVE:
                    a.owner.addPotionEffect(new PotionEffect(Potion.regeneration.id, 60, 1));
                    a.owner.addPotionEffect(new PotionEffect(Potion.damageBoost.id, 60, 0));
                    break;
                default:
                    break;
            }
        }
    }

    public static void clearAll() {
        ACTIVE.clear();
    }

    public static boolean isInside(EntityLivingBase e) {
        for (int i = 0; i < ACTIVE.size(); i++) {
            Active a = ACTIVE.get(i);
            double dx = e.posX - a.x;
            double dy = e.posY - a.y;
            double dz = e.posZ - a.z;
            if (dx * dx + dy * dy + dz * dz <= (double) (a.def.radius * a.def.radius)) return true;
        }
        return false;
    }
}
