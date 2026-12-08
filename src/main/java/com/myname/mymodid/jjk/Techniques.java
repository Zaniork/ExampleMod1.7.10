package com.myname.mymodid.jjk;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

import com.myname.mymodid.jjk.entity.EntityCurse;

/**
 * Registro de tecnicas amaldicoadas. Cada tecnica e um Def com custo, recarga,
 * alcance, dano e um efeito. Novas tecnicas entram em registerAll() sem mexer
 * no resto do sistema.
 */
public final class Techniques {

    public enum Effect {
        STRIKE, DIVERGENT, PULL, REPEL, BEAM, DISMANTLE, CLEAVE, TRANSFIG, BLOOD, SPEECH, NAIL, RATIO, SWAP,
        SUMMON_DOG, SUMMON_NUE, SUMMON_CURSE, HEAL_SELF, HEAL_OTHER, SHIELD, DASH
    }

    public static final class Def {
        public final String id;
        public final String name;
        public final String desc;
        public final String category;
        public final int grade;
        public final int cost;
        public final int cooldown;
        public final int range;
        public final float damage;
        public final Effect effect;
        public final int fx;

        public Def(String id, String name, String category, int grade, int cost, int cooldown, int range, float damage,
                Effect effect, int fx, String desc) {
            this.id = id;
            this.name = name;
            this.category = category;
            this.grade = grade;
            this.cost = cost;
            this.cooldown = cooldown;
            this.range = range;
            this.damage = damage;
            this.effect = effect;
            this.fx = fx;
            this.desc = desc;
        }
    }

    public static final ArrayList<Def> ALL = new ArrayList<Def>();
    private static final HashMap<String, Integer> INDEX = new HashMap<String, Integer>();

    static {
        registerAll();
    }

    private Techniques() {
    }

    private static void add(String id, String name, String cat, int grade, int cost, int cd, int range, float dmg,
            Effect effect, int fx, String desc) {
        INDEX.put(id, Integer.valueOf(ALL.size()));
        ALL.add(new Def(id, name, cat, grade, cost, cd, range, dmg, effect, fx, desc));
    }

    private static void registerAll() {
        add("cursed_strike", "Golpe Amaldicoado", "OFENSIVA", 0, 15, 20, 4, 5.0F, Effect.STRIKE,
                JJKFx.FX_STRIKE, "Concentra energia no punho e golpeia o alvo a frente.");
        add("flash_step", "Passo Relampago", "MOBILIDADE", 0, 12, 60, 5, 0.0F, Effect.DASH,
                JJKFx.FX_DODGE, "Deslocamento curto com invulnerabilidade momentanea.");
        add("divergent_fist", "Punho Divergente", "OFENSIVA", 1, 30, 80, 4, 11.0F, Effect.DIVERGENT,
                JJKFx.FX_DIVERGENT, "Golpe de impactos duplos que arremessa o inimigo.");
        add("ratio_technique", "Tecnica da Proporcao 7:3", "OFENSIVA", 1, 28, 100, 4, 12.0F, Effect.RATIO,
                JJKFx.FX_RATIO, "Explora o ponto fraco do alvo e causa dano critico.");
        add("blood_piercing", "Sangue Perfurante", "OFENSIVA", 1, 35, 100, 18, 12.0F, Effect.BLOOD,
                JJKFx.FX_BLOOD, "Endurece o sangue em uma agulha e recupera vida ao acertar.");
        add("straw_doll", "Boneca de Palha: Hairpin", "OFENSIVA", 1, 30, 90, 12, 9.0F, Effect.NAIL,
                JJKFx.FX_NAIL, "Pregos amaldicoados explodem no alvo.");
        add("cursed_speech", "Fala Amaldicoada: Nao se Mova", "CONTROLE", 1, 30, 160, 10, 0.0F, Effect.SPEECH,
                JJKFx.FX_SPEECH, "Ordem amaldicoada que prende e enfraquece quem ouvir.");
        add("simple_domain", "Dominio Simples", "DEFESA", 1, 35, 200, 0, 0.0F, Effect.SHIELD,
                JJKFx.FX_SHIELD, "Barreira circular que anula pressao de dominios e protege.");
        add("divine_dogs", "Caes Divinos", "INVOCACAO", 1, 40, 300, 0, 0.0F, Effect.SUMMON_DOG,
                JJKFx.FX_SUMMON, "Invoca duas sombras caninas que lutam ao seu lado.");
        add("nue", "Nue", "INVOCACAO", 1, 35, 240, 12, 6.0F, Effect.SUMMON_NUE,
                JJKFx.FX_SUMMON, "Invoca uma sombra alada veloz.");
        add("boogie_woogie", "Boogie Woogie", "MOBILIDADE", 2, 25, 120, 24, 0.0F, Effect.SWAP,
                JJKFx.FX_SWAP, "Troca de posicao com o alvo em um estalo.");
        add("limitless_blue", "Limitless: Azul", "OFENSIVA", 2, 45, 140, 16, 10.0F, Effect.PULL,
                JJKFx.FX_BLUE, "Atracao espacial que puxa e tritura tudo em volta.");
        add("dismantle", "Dismantle", "OFENSIVA", 2, 30, 70, 20, 10.0F, Effect.DISMANTLE,
                JJKFx.FX_SLASH, "Corte amaldicoado invisivel e instantaneo.");
        add("cleave", "Cleave", "OFENSIVA", 2, 35, 90, 8, 12.0F, Effect.CLEAVE,
                JJKFx.FX_SLASH, "Corte que se adapta e fere mais quem esta saudavel.");
        add("idle_transfiguration", "Transfiguracao Ociosa", "OFENSIVA", 2, 40, 140, 6, 10.0F, Effect.TRANSFIG,
                JJKFx.FX_TRANSFIG, "Remodela a alma do alvo causando dano e fraqueza.");
        add("reverse_self", "Tecnica Reversa (Auto)", "SUPORTE", 2, 50, 200, 0, 0.0F, Effect.HEAL_SELF,
                JJKFx.FX_HEAL, "Converte energia negativa em positiva e cura a si mesmo.");
        add("curse_manipulation", "Manipulacao de Maldicoes", "INVOCACAO", 2, 60, 400, 0, 0.0F, Effect.SUMMON_CURSE,
                JJKFx.FX_SUMMON, "Engole uma maldicao e a invoca como aliada.");
        add("limitless_red", "Limitless: Vermelho", "OFENSIVA", 3, 60, 240, 12, 18.0F, Effect.REPEL,
                JJKFx.FX_RED, "Repulsao espacial que arremessa tudo para longe.");
        add("hollow_purple", "Vazio Roxo", "OFENSIVA", 3, 120, 600, 40, 40.0F, Effect.BEAM,
                JJKFx.FX_PURPLE, "Colide azul e vermelho, apagando o que estiver na frente.");
        add("reverse_other", "Tecnica Reversa (Outros)", "SUPORTE", 3, 80, 300, 10, 0.0F, Effect.HEAL_OTHER,
                JJKFx.FX_HEAL, "Cura outro jogador proximo com energia positiva.");
    }

    public static int count() {
        return ALL.size();
    }

    public static Def get(int i) {
        return i >= 0 && i < ALL.size() ? ALL.get(i) : null;
    }

    public static int indexOf(String id) {
        Integer i = INDEX.get(id);
        return i == null ? -1 : i.intValue();
    }

    public static Def byId(String id) {
        int i = indexOf(id);
        return i < 0 ? null : ALL.get(i);
    }

    public static String nameOf(String id) {
        Def d = byId(id);
        return d == null ? "Desconhecida" : d.name;
    }

    public static boolean canLearn(PlayerData d, Def def) {
        return def != null && d.grade.ordinal() >= def.grade && !d.knows(def.id);
    }

    public static boolean learn(EntityPlayer p, PlayerData d, int index) {
        Def def = get(index);
        if (def == null) return false;
        if (d.knows(def.id)) {
            d.tell("Voce ja conhece " + def.name + ".");
            return false;
        }
        if (d.grade.ordinal() < def.grade) {
            d.tell("Requer " + Grade.byIndex(def.grade).display + " para aprender " + def.name + ".");
            return false;
        }
        int cost = d.learnCost(def);
        if (d.xp < cost) {
            d.tell("XP insuficiente: " + cost + " necessario.");
            return false;
        }
        d.xp -= cost;
        d.unlock(def.id);
        d.tell("Voce aprendeu " + def.name + "!");
        JJKNetwork.toast(p, "NOVA TECNICA: " + def.name, 0xFFB388FF);
        JJKFx.server(p.worldObj, JJKFx.FX_GRADE_UP, p.posX, p.posY + 1.0D, p.posZ, 0, 0, 24, "random.levelup");
        d.sync();
        return true;
    }

    // ------------------------------------------------------------------ uso

    public static void useSelected(EntityPlayer p, PlayerData d) {
        int i = indexOf(d.selected);
        if (i < 0) i = 0;
        use(p, d, i);
    }

    public static void cycle(EntityPlayer p, PlayerData d) {
        if (d.unlocked.isEmpty()) return;
        int cur = indexOf(d.selected);
        for (int step = 1; step <= ALL.size(); step++) {
            int idx = (cur + step) % ALL.size();
            Def def = ALL.get(idx);
            if (d.knows(def.id) && d.grade.ordinal() >= def.grade) {
                d.selected = def.id;
                d.tell("Tecnica selecionada: " + def.name);
                d.sync();
                return;
            }
        }
    }

    public static void use(EntityPlayer p, PlayerData d, int index) {
        if (p.worldObj.isRemote) return;
        Def def = get(index);
        if (def == null) return;
        if (d.restriction == Restriction.HEAVENLY) {
            d.tell("Restricao Celestial: sem energia amaldicoada.");
            return;
        }
        if (!d.knows(def.id)) {
            d.tell("Voce ainda nao aprendeu " + def.name + ".");
            return;
        }
        if (d.grade.ordinal() < def.grade) {
            d.tell("Seu grau atual nao permite usar " + def.name + ".");
            return;
        }
        if (d.cooldowns[index] > 0) {
            d.tell(def.name + " em recarga (" + (int) Math.ceil(d.cooldowns[index] / 20.0D) + "s).");
            return;
        }
        if (d.trainingType >= 0) {
            Training.interrupt(p, d, "voce entrou em combate.");
        }
        int cost = CursedEnergy.cost(d, def.cost);
        if (!CursedEnergy.spend(p, d, cost)) return;

        d.cooldowns[index] = def.cooldown;
        d.selected = def.id;
        apply(p, d, def);
        d.sync();
    }

    private static void apply(EntityPlayer p, PlayerData d, Def def) {
        World w = p.worldObj;
        // O dano base da tecnica e multiplicado pelo CombatSystem (grau, cla, restricao, treino)
        // para nao contar o bonus duas vezes.
        float damage = def.damage * (1.0F + Math.min(0.30F, d.tPerc * 0.01F));

        switch (def.effect) {
            case STRIKE: {
                EntityLivingBase t = rayTarget(p, def.range);
                double[] hit = t == null ? rayEnd(p, def.range) : new double[]{t.posX, t.posY + t.height * 0.5D, t.posZ};
                if (t != null) {
                    hurt(p, t, damage);
                    knock(p, t, 0.45D);
                }
                JJKFx.server(w, JJKFx.FX_STRIKE, hit[0], hit[1], hit[2], 0, 0, 10, "random.bowhit");
                break;
            }
            case DIVERGENT: {
                EntityLivingBase t = rayTarget(p, def.range);
                double[] hit = t == null ? rayEnd(p, def.range) : new double[]{t.posX, t.posY + t.height * 0.5D, t.posZ};
                if (t != null) {
                    hurt(p, t, damage * 1.15F);
                    knock(p, t, 1.1D);
                    List<EntityLivingBase> list = area(p, 3.0D);
                    for (int i = 0; i < list.size(); i++) {
                        if (list.get(i) != t) hurt(p, list.get(i), damage * 0.35F);
                    }
                }
                JJKFx.server(w, JJKFx.FX_DIVERGENT, hit[0], hit[1], hit[2], 0, 0, 30, "random.explode");
                break;
            }
            case PULL: {
                Vec3 center = eye(p).addVector(look(p).xCoord * Math.min(8.0D, def.range),
                        look(p).yCoord * Math.min(8.0D, def.range), look(p).zCoord * Math.min(8.0D, def.range));
                List<EntityLivingBase> list = p.worldObj.getEntitiesWithinAABB(EntityLivingBase.class,
                        p.boundingBox.expand(def.range, def.range, def.range));
                for (int i = 0; i < list.size(); i++) {
                    EntityLivingBase e = list.get(i);
                    if (!canHit(p, e)) continue;
                    double dx = center.xCoord - e.posX;
                    double dy = center.yCoord - (e.posY + e.height * 0.5D);
                    double dz = center.zCoord - e.posZ;
                    double dist = Math.sqrt(dx * dx + dy * dy + dz * dz);
                    if (dist > def.range || dist < 0.2D) continue;
                    e.motionX += dx / dist * 0.85D;
                    e.motionY += dy / dist * 0.55D + 0.15D;
                    e.motionZ += dz / dist * 0.85D;
                    e.velocityChanged = true;
                    hurt(p, e, damage * 0.5F);
                }
                JJKFx.server(w, JJKFx.FX_BLUE, center.xCoord, center.yCoord, center.zCoord, 0, 0, 40,
                        "mob.endermen.portal");
                break;
            }
            case REPEL: {
                Vec3 center = eye(p).addVector(look(p).xCoord * 4.0D, look(p).yCoord * 4.0D, look(p).zCoord * 4.0D);
                List<EntityLivingBase> list = area(p, def.range);
                for (int i = 0; i < list.size(); i++) {
                    EntityLivingBase e = list.get(i);
                    double dx = e.posX - center.xCoord;
                    double dz = e.posZ - center.zCoord;
                    double dist = Math.sqrt(dx * dx + dz * dz);
                    if (dist < 0.1D) dist = 0.1D;
                    e.motionX += dx / dist * 1.6D;
                    e.motionY += 0.5D;
                    e.motionZ += dz / dist * 1.6D;
                    e.velocityChanged = true;
                    hurt(p, e, damage);
                    e.addPotionEffect(new PotionEffect(Potion.moveSlowdown.id, 60, 1));
                }
                JJKFx.server(w, JJKFx.FX_RED, center.xCoord, center.yCoord, center.zCoord, 0, 0, 40, "random.explode");
                break;
            }
            case BEAM: {
                Vec3 start = eye(p);
                Vec3 dir = look(p);
                Vec3 end = start.addVector(dir.xCoord * def.range, dir.yCoord * def.range, dir.zCoord * def.range);
                MovingObjectPosition mop = p.worldObj.rayTraceBlocks(start, end);
                if (mop != null) end = mop.hitVec;
                List<EntityLivingBase> list = p.worldObj.getEntitiesWithinAABB(EntityLivingBase.class,
                        p.boundingBox.expand(def.range, def.range, def.range));
                for (int i = 0; i < list.size(); i++) {
                    EntityLivingBase e = list.get(i);
                    if (!canHit(p, e)) continue;
                    Vec3 c = Vec3.createVectorHelper(e.posX, e.posY + e.height * 0.5D, e.posZ);
                    Vec3 rel = c.subtract(start);
                    double t = rel.dotProduct(dir);
                    if (t < 0.0D || t > def.range) continue;
                    Vec3 proj = start.addVector(dir.xCoord * t, dir.yCoord * t, dir.zCoord * t);
                    if (proj.distanceTo(c) > 2.4D) continue;
                    hurt(p, e, (float) (damage * (1.0D - 0.4D * (t / def.range))));
                    knock(p, e, 1.4D);
                    e.setFire(5);
                }
                double dx = end.xCoord - start.xCoord;
                double dz = end.zCoord - start.zCoord;
                JJKFx.server(w, JJKFx.FX_PURPLE, start.xCoord + dx * 0.5D, start.yCoord + 0.2D,
                        start.zCoord + dz * 0.5D, dx, dz, 80, "mob.wither.spawn");
                break;
            }
            case DISMANTLE: {
                EntityLivingBase t = rayTarget(p, def.range);
                double[] hit = t == null ? rayEnd(p, def.range) : new double[]{t.posX, t.posY + t.height * 0.5D, t.posZ};
                if (t != null) {
                    hurt(p, t, damage);
                    JJKFx.line(w, p.posX, p.posY + 1.2D, p.posZ, hit[0], hit[1], hit[2], 0.95F, 0.95F, 1.0F, 20, "crit");
                }
                JJKFx.server(w, JJKFx.FX_SLASH, hit[0], hit[1], hit[2], 0, 0, 20, "mob.blaze.hit");
                break;
            }
            case CLEAVE: {
                EntityLivingBase t = rayTarget(p, def.range);
                double[] hit = t == null ? rayEnd(p, def.range) : new double[]{t.posX, t.posY + t.height * 0.5D, t.posZ};
                if (t != null) {
                    float ratio = t.getMaxHealth() > 0.0F ? t.getHealth() / t.getMaxHealth() : 1.0F;
                    hurt(p, t, damage * (1.7F - 0.7F * ratio));
                    JJKFx.line(w, p.posX, p.posY + 1.2D, p.posZ, hit[0], hit[1], hit[2], 0.9F, 0.2F, 0.2F, 18, "crit");
                }
                JJKFx.server(w, JJKFx.FX_SLASH, hit[0], hit[1], hit[2], 0, 0, 20, "mob.blaze.hit");
                break;
            }
            case TRANSFIG: {
                EntityLivingBase t = rayTarget(p, def.range);
                double[] hit = t == null ? rayEnd(p, def.range) : new double[]{t.posX, t.posY + t.height * 0.5D, t.posZ};
                if (t != null) {
                    hurt(p, t, damage);
                    t.addPotionEffect(new PotionEffect(Potion.weakness.id, 160, 1));
                    t.addPotionEffect(new PotionEffect(Potion.wither.id, 80, 0));
                }
                JJKFx.server(w, JJKFx.FX_TRANSFIG, hit[0], hit[1], hit[2], 0, 0, 26, "mob.wither.idle");
                break;
            }
            case BLOOD: {
                EntityLivingBase t = rayTarget(p, def.range);
                double[] hit = t == null ? rayEnd(p, def.range) : new double[]{t.posX, t.posY + t.height * 0.5D, t.posZ};
                if (t != null) {
                    hurt(p, t, damage);
                    p.heal(damage * 0.2F);
                }
                JJKFx.server(w, JJKFx.FX_BLOOD, hit[0], hit[1], hit[2], 0, 0, 24, "random.drink");
                break;
            }
            case SPEECH: {
                List<EntityLivingBase> list = area(p, def.range);
                int hits = 0;
                for (int i = 0; i < list.size(); i++) {
                    EntityLivingBase e = list.get(i);
                    if (!canHit(p, e)) continue;
                    e.addPotionEffect(new PotionEffect(Potion.moveSlowdown.id, 100, 6));
                    e.addPotionEffect(new PotionEffect(Potion.weakness.id, 100, 1));
                    hits++;
                }
                if (hits > 0) d.tell("Sua ordem amaldicoada alcancou " + hits + " alvo(s).");
                JJKFx.server(w, JJKFx.FX_SPEECH, p.posX, p.posY + 1.4D, p.posZ, 0, 0, 20, "random.orb");
                break;
            }
            case NAIL: {
                EntityLivingBase t = rayTarget(p, def.range);
                double[] hit = t == null ? rayEnd(p, def.range) : new double[]{t.posX, t.posY + 1.0D, t.posZ};
                List<EntityLivingBase> list = p.worldObj.getEntitiesWithinAABB(EntityLivingBase.class,
                        p.boundingBox.expand(def.range + 4.0D, def.range + 4.0D, def.range + 4.0D));
                for (int i = 0; i < list.size(); i++) {
                    EntityLivingBase e = list.get(i);
                    if (!canHit(p, e)) continue;
                    double dx = e.posX - hit[0];
                    double dz = e.posZ - hit[2];
                    if (dx * dx + dz * dz <= 9.0D) hurt(p, e, damage);
                }
                JJKFx.server(w, JJKFx.FX_NAIL, hit[0], hit[1], hit[2], 0, 0, 30, "random.explode");
                break;
            }
            case RATIO: {
                EntityLivingBase t = rayTarget(p, def.range);
                double[] hit = t == null ? rayEnd(p, def.range) : new double[]{t.posX, t.posY + t.height * 0.5D, t.posZ};
                if (t != null) {
                    float crit = 1.0F;
                    int chance = 15 + d.clan.critBonus + d.tPerc;
                    if (p.worldObj.rand.nextInt(100) < chance) {
                        crit = 1.8F;
                        d.tell("Ponto fraco atingido!");
                    }
                    hurt(p, t, damage * crit);
                }
                JJKFx.server(w, JJKFx.FX_RATIO, hit[0], hit[1], hit[2], 0, 0, 24, "random.successful_hit");
                break;
            }
            case SWAP: {
                EntityLivingBase t = rayTarget(p, def.range);
                if (t == null) {
                    d.tell("Nenhum alvo para o Boogie Woogie.");
                    JJKFx.server(w, JJKFx.FX_SWAP, p.posX, p.posY + 1.0D, p.posZ, 0, 0, 12, "mob.endermen.portal");
                } else {
                    double ox = p.posX;
                    double oy = p.posY;
                    double oz = p.posZ;
                    double tx = t.posX;
                    double ty = t.posY;
                    double tz = t.posZ;
                    p.setPositionAndUpdate(tx, ty, tz);
                    t.setPositionAndUpdate(ox, oy, oz);
                    JJKFx.server(w, JJKFx.FX_SWAP, p.posX, p.posY + 1.0D, p.posZ, tx, tz, 24, "mob.endermen.portal");
                }
                break;
            }
            case SUMMON_DOG: {
                for (int i = 0; i < 2; i++) {
                    Vec3 pos = eye(p).addVector(look(p).xCoord * 2.0D + (i == 0 ? 1.0D : -1.0D), 0.0D,
                            look(p).zCoord * 2.0D);
                    EntityCurse c = JJKEntities.spawn(w, pos.xCoord, p.posY, pos.zCoord, 1, true,
                            p.getCommandSenderName());
                    if (c != null) c.setCustomNameTag("Cao Divino de " + p.getCommandSenderName());
                }
                JJKFx.server(w, JJKFx.FX_SUMMON, p.posX, p.posY + 1.0D, p.posZ, 0, 0, 26, "mob.wolf.growl");
                break;
            }
            case SUMMON_NUE: {
                EntityCurse c = JJKEntities.spawn(w, p.posX + look(p).xCoord * 2.0D, p.posY,
                        p.posZ + look(p).zCoord * 2.0D, 1, true, p.getCommandSenderName());
                if (c != null) c.setCustomNameTag("Nue de " + p.getCommandSenderName());
                JJKFx.server(w, JJKFx.FX_SUMMON, p.posX, p.posY + 1.5D, p.posZ, 0, 0, 26, "mob.enderdragon.flap");
                break;
            }
            case SUMMON_CURSE: {
                int tier = d.grade.ordinal() >= Grade.GRADE_1.ordinal() ? 3 : 2;
                EntityCurse c = JJKEntities.spawn(w, p.posX + look(p).xCoord * 2.5D, p.posY,
                        p.posZ + look(p).zCoord * 2.5D, tier, true, p.getCommandSenderName());
                if (c != null) c.setCustomNameTag("Maldicao de " + p.getCommandSenderName());
                JJKFx.server(w, JJKFx.FX_SUMMON, p.posX, p.posY + 1.0D, p.posZ, 0, 0, 30, "mob.wither.spawn");
                break;
            }
            case HEAL_SELF: {
                p.heal(6.0F + d.tControl * 0.1F);
                p.addPotionEffect(new PotionEffect(Potion.regeneration.id, 80, 1));
                d.tell("Tecnica reversa: ferimentos fechando.");
                JJKFx.server(w, JJKFx.FX_HEAL, p.posX, p.posY + 1.2D, p.posZ, 0, 0, 18, "random.levelup");
                break;
            }
            case HEAL_OTHER: {
                List<EntityPlayer> players = w.playerEntities;
                EntityPlayer best = null;
                double bestD = 100.0D;
                for (int i = 0; i < players.size(); i++) {
                    EntityPlayer o = players.get(i);
                    if (o == p || o.isDead || o.getHealth() >= o.getMaxHealth()) continue;
                    double dist = o.getDistanceSqToEntity(p);
                    if (dist < bestD) {
                        bestD = dist;
                        best = o;
                    }
                }
                if (best == null) {
                    d.tell("Nenhum aliado ferido por perto.");
                } else {
                    best.heal(8.0F);
                    best.addPotionEffect(new PotionEffect(Potion.regeneration.id, 60, 1));
                    d.tell("Voce curou " + best.getCommandSenderName() + ".");
                    JJKFx.server(w, JJKFx.FX_HEAL, best.posX, best.posY + 1.2D, best.posZ, 0, 0, 18, "random.levelup");
                }
                break;
            }
            case SHIELD: {
                p.addPotionEffect(new PotionEffect(Potion.resistance.id, 240, 2));
                p.addPotionEffect(new PotionEffect(Potion.regeneration.id, 80, 0));
                JJKFx.server(w, JJKFx.FX_SHIELD, p.posX, p.posY + 1.0D, p.posZ, 0, 0, 40, "random.anvil_land");
                break;
            }
            case DASH: {
                Vec3 dir = look(p);
                for (int step = 5; step >= 1; step--) {
                    double nx = p.posX + dir.xCoord * step;
                    double ny = p.posY + dir.yCoord * step;
                    double nz = p.posZ + dir.zCoord * step;
                    if (isSafe(w, nx, ny, nz)) {
                        p.setPositionAndUpdate(nx, ny, nz);
                        break;
                    }
                }
                p.hurtResistantTime = 18;
                p.fallDistance = 0.0F;
                d.dodgeCooldown = 60;
                JJKFx.server(w, JJKFx.FX_DODGE, p.posX, p.posY + 0.8D, p.posZ, 0, 0, 14, "mob.endermen.portal");
                break;
            }
            default:
                break;
        }
    }

    // ------------------------------------------------------------------ utilidades de combate

    public static boolean canHit(EntityPlayer p, EntityLivingBase e) {
        if (e == null || e == p || e.isDead || !e.isEntityAlive()) return false;
        if (e instanceof EntityCurse) {
            EntityCurse c = (EntityCurse) e;
            if (c.isFriendly() && c.getOwnerName().equals(p.getCommandSenderName())) return false;
        }
        if (e instanceof com.myname.mymodid.jjk.entity.EntitySorcerer) {
            com.myname.mymodid.jjk.entity.EntitySorcerer s =
                    (com.myname.mymodid.jjk.entity.EntitySorcerer) e;
            if (s.isFriendly() && s.getOwnerName().equals(p.getCommandSenderName())) return false;
        }
        return true;
    }

    public static List<EntityLivingBase> area(EntityPlayer p, double radius) {
        List<EntityLivingBase> raw = p.worldObj.getEntitiesWithinAABB(EntityLivingBase.class,
                p.boundingBox.expand(radius, radius + 2.0D, radius));
        ArrayList<EntityLivingBase> out = new ArrayList<EntityLivingBase>();
        for (int i = 0; i < raw.size(); i++) {
            EntityLivingBase e = raw.get(i);
            if (canHit(p, e)) out.add(e);
        }
        return out;
    }

    public static EntityLivingBase rayTarget(EntityPlayer p, double range) {
        Vec3 start = eye(p);
        Vec3 dir = look(p);
        Vec3 end = start.addVector(dir.xCoord * range, dir.yCoord * range, dir.zCoord * range);
        MovingObjectPosition mop = p.worldObj.rayTraceBlocks(start, end);
        if (mop != null) end = mop.hitVec;

        EntityLivingBase best = null;
        double bestT = range + 1.0D;
        List<EntityLivingBase> list = p.worldObj.getEntitiesWithinAABB(EntityLivingBase.class,
                p.boundingBox.expand(range, range, range));
        for (int i = 0; i < list.size(); i++) {
            EntityLivingBase e = list.get(i);
            if (!canHit(p, e)) continue;
            Vec3 c = Vec3.createVectorHelper(e.posX, e.posY + e.height * 0.5D, e.posZ);
            Vec3 rel = c.subtract(start);
            double t = rel.dotProduct(dir);
            if (t < 0.0D || t > range) continue;
            Vec3 proj = start.addVector(dir.xCoord * t, dir.yCoord * t, dir.zCoord * t);
            if (proj.distanceTo(c) > 1.35D) continue;
            if (t < bestT) {
                bestT = t;
                best = e;
            }
        }
        return best;
    }

    public static double[] rayEnd(EntityPlayer p, double range) {
        Vec3 start = eye(p);
        Vec3 dir = look(p);
        Vec3 end = start.addVector(dir.xCoord * range, dir.yCoord * range, dir.zCoord * range);
        MovingObjectPosition mop = p.worldObj.rayTraceBlocks(start, end);
        if (mop != null) end = mop.hitVec;
        return new double[]{end.xCoord, end.yCoord, end.zCoord};
    }

    public static Vec3 eye(EntityPlayer p) {
        return Vec3.createVectorHelper(p.posX, p.posY + p.getEyeHeight(), p.posZ);
    }

    public static Vec3 look(EntityPlayer p) {
        return p.getLookVec();
    }

    public static void hurt(EntityPlayer p, EntityLivingBase e, float amount) {
        e.attackEntityFrom(DamageSource.causePlayerDamage(p), amount);
    }

    public static void knock(EntityPlayer p, EntityLivingBase e, double power) {
        double dx = e.posX - p.posX;
        double dz = e.posZ - p.posZ;
        double len = MathHelper.sqrt_double(dx * dx + dz * dz);
        if (len < 0.01D) len = 0.01D;
        e.motionX += dx / len * power;
        e.motionZ += dz / len * power;
        e.motionY += 0.35D;
        e.velocityChanged = true;
    }

    public static boolean isSafe(World w, double x, double y, double z) {
        int bx = MathHelper.floor_double(x);
        int by = MathHelper.floor_double(y);
        int bz = MathHelper.floor_double(z);
        return w.isAirBlock(bx, by, bz) && w.isAirBlock(bx, by + 1, bz);
    }
}
