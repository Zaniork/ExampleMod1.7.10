package com.myname.mymodid.jjk.entity;

import java.util.List;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAIAttackOnCollide;
import net.minecraft.entity.ai.EntityAIHurtByTarget;
import net.minecraft.entity.ai.EntityAILookIdle;
import net.minecraft.entity.ai.EntityAINearestAttackableTarget;
import net.minecraft.entity.ai.EntityAISwimming;
import net.minecraft.entity.ai.EntityAIWander;
import net.minecraft.entity.ai.EntityAIWatchClosest;
import net.minecraft.entity.monster.EntityMob;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.DamageSource;
import net.minecraft.world.World;

import com.myname.mymodid.jjk.JJKConfig;
import com.myname.mymodid.jjk.JJKEntities;
import com.myname.mymodid.jjk.JJKFx;
import com.myname.mymodid.jjk.JJKItems;

/**
 * Maldicao jujutsu com 5 graus (0 = grau 4 ... 4 = grau especial).
 * Cada grau tem vida, dano, velocidade, ataque a distancia e comportamento
 * proprios. O chefe (grau 4) tem tres fases de combate.
 */
public class EntityCurse extends EntityMob {

    private static final double[] HEALTH = {20.0D, 44.0D, 80.0D, 150.0D, 320.0D};
    private static final String[] TIER_NAME = {"Maldicao Grau 4", "Maldicao Grau 3", "Maldicao Grau 2",
        "Maldicao Grau 1", "Maldicao de Grau Especial"};

    private int tier;
    private boolean friendly;
    private int abilityTimer = 40;
    private int phase = 1;
    private boolean ready;

    public EntityCurse(World world) {
        this(world, false);
    }

    public EntityCurse(World world, boolean friendly) {
        super(world);
        this.friendly = friendly;
        this.experienceValue = 5;
        this.setSize(0.85F, 1.75F);
        this.dataWatcher.updateObject(21, Byte.valueOf((byte) (friendly ? 1 : 0)));
        setupAI(friendly);
    }

    @Override
    protected void entityInit() {
        super.entityInit();
        this.dataWatcher.addObject(20, Byte.valueOf((byte) 0));
        this.dataWatcher.addObject(21, Byte.valueOf((byte) 0));
        this.dataWatcher.addObject(22, "");
        this.dataWatcher.addObject(23, Byte.valueOf((byte) 1));
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        this.getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(20.0D);
        this.getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(0.26D);
        this.getEntityAttribute(SharedMonsterAttributes.attackDamage).setBaseValue(3.0D);
        this.getEntityAttribute(SharedMonsterAttributes.followRange).setBaseValue(28.0D);
    }

    private void setupAI(boolean ally) {
        this.tasks.addTask(1, new EntityAISwimming(this));
        if (ally) {
            this.tasks.addTask(2, new EntityAIAttackOnCollide(this, EntityMob.class, 1.0D, true));
        } else {
            this.tasks.addTask(2, new EntityAIAttackOnCollide(this, EntityPlayer.class, 1.0D, true));
        }
        this.tasks.addTask(3, new EntityAIWander(this, 1.0D));
        this.tasks.addTask(4, new EntityAIWatchClosest(this, EntityPlayer.class, 8.0F));
        this.tasks.addTask(5, new EntityAILookIdle(this));
        this.targetTasks.addTask(1, new EntityAIHurtByTarget(this, true));
        if (ally) {
            this.targetTasks.addTask(2, new EntityAINearestAttackableTarget(this, EntityMob.class, 0, false));
        } else {
            this.targetTasks.addTask(2, new EntityAINearestAttackableTarget(this, EntityPlayer.class, 0, true));
        }
    }

    // ------------------------------------------------------------------ configuracao

    public int getTier() {
        return this.dataWatcher.getWatchableObjectByte(20);
    }

    public void setTier(int t) {
        if (t < 0) t = 0;
        if (t > 4) t = 4;
        this.tier = t;
        this.dataWatcher.updateObject(20, Byte.valueOf((byte) t));
        double hp = HEALTH[t];
        this.getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(hp);
        this.setHealth((float) hp);
        this.getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(0.26D + t * 0.025D);
        this.getEntityAttribute(SharedMonsterAttributes.attackDamage).setBaseValue(3.0D + t * 4.0D);
        this.getEntityAttribute(SharedMonsterAttributes.followRange).setBaseValue(26.0D + t * 8.0D);
        this.setSize(0.8F + t * 0.12F, 1.6F + t * 0.18F);
        this.experienceValue = 5 + t * 20;
        if (this.getCustomNameTag() == null || this.getCustomNameTag().length() == 0) {
            this.setCustomNameTag(TIER_NAME[t]);
        }
    }

    public boolean isFriendly() {
        return this.dataWatcher.getWatchableObjectByte(21) == 1;
    }

    public void setFriendly(boolean f, String owner) {
        this.friendly = f;
        this.dataWatcher.updateObject(21, Byte.valueOf((byte) (f ? 1 : 0)));
        this.dataWatcher.updateObject(22, owner == null ? "" : owner);
    }

    public String getOwnerName() {
        return this.dataWatcher.getWatchableObjectString(22);
    }

    @Override
    public void setAttackTarget(EntityLivingBase target) {
        if (target instanceof EntityPlayer && isFriendly()) return;
        if (target instanceof EntityCurse && ((EntityCurse) target).isFriendly() == isFriendly()) return;
        super.setAttackTarget(target);
    }

    @Override
    public boolean getCanSpawnHere() {
        return this.worldObj.checkNoEntityCollision(this.boundingBox)
                && this.worldObj.getCollidingBoundingBoxes(this, this.boundingBox).isEmpty()
                && !this.worldObj.isAnyLiquid(this.boundingBox);
    }

    // ------------------------------------------------------------------ comportamento

    @Override
    public void onLivingUpdate() {
        super.onLivingUpdate();
        if (this.worldObj.isRemote) return;

        if (!ready) {
            ready = true;
            setTier(this.tier);
        }

        if (abilityTimer > 0) abilityTimer--;

        EntityLivingBase target = getAttackTarget();
        if (target != null && (!target.isEntityAlive() || target.isDead)) {
            setAttackTarget(null);
            target = null;
        }

        if (isFriendly() && (target == null || target instanceof EntityPlayer)) {
            EntityLivingBase hostile = findHostile(24.0D);
            if (hostile != null) setAttackTarget(hostile);
        }

        if (target != null && abilityTimer <= 0) {
            double dist = getDistanceToEntity(target);
            if (tier >= 1 && dist > 3.5D && dist < 24.0D && canEntityBeSeen(target)) {
                curseBolt(target);
                abilityTimer = Math.max(30, 110 - tier * 15);
            } else if (tier >= 3 && dist <= 6.0D) {
                shockwave();
                abilityTimer = 160 - tier * 15;
            }
        }

        if (tier >= 4) updateBoss();
    }

    private EntityLivingBase findHostile(double range) {
        List<EntityLivingBase> list = this.worldObj.getEntitiesWithinAABB(EntityLivingBase.class,
                this.boundingBox.expand(range, 6.0D, range));
        EntityLivingBase best = null;
        double bestDist = range * range;
        for (int i = 0; i < list.size(); i++) {
            EntityLivingBase e = list.get(i);
            if (e == this || e instanceof EntityPlayer) continue;
            if (e instanceof EntityCurse && ((EntityCurse) e).isFriendly()) continue;
            if (!(e instanceof EntityMob)) continue;
            double dd = getDistanceSqToEntity(e);
            if (dd < bestDist) {
                bestDist = dd;
                best = e;
            }
        }
        return best;
    }

    private void curseBolt(EntityLivingBase target) {
        float dmg = 2.5F + tier * 2.5F;
        target.attackEntityFrom(DamageSource.causeMobDamage(this), dmg);
        target.addPotionEffect(new PotionEffect(Potion.moveSlowdown.id, 40, 0));
        JJKFx.server(this.worldObj, JJKFx.FX_CURSE_BOLT, this.posX, this.posY + 1.4D, this.posZ,
                target.posX - this.posX, target.posZ - this.posZ, 16, "mob.blaze.bite");
        this.playSound("mob.blaze.breathe", 0.9F, 1.0F);
    }

    private void shockwave() {
        List<EntityLivingBase> list = this.worldObj.getEntitiesWithinAABB(EntityLivingBase.class,
                this.boundingBox.expand(7.0D, 4.0D, 7.0D));
        for (int i = 0; i < list.size(); i++) {
            EntityLivingBase e = list.get(i);
            if (e == this) continue;
            if (e instanceof EntityCurse && ((EntityCurse) e).isFriendly() == isFriendly()) continue;
            if (e instanceof EntityPlayer && isFriendly()) continue;
            e.attackEntityFrom(DamageSource.causeMobDamage(this), 3.0F + tier * 2.0F);
            double dx = e.posX - this.posX;
            double dz = e.posZ - this.posZ;
            double len = Math.sqrt(dx * dx + dz * dz);
            if (len < 0.1D) len = 0.1D;
            e.motionX += dx / len * 0.9D;
            e.motionY += 0.45D;
            e.motionZ += dz / len * 0.9D;
            e.velocityChanged = true;
        }
        JJKFx.server(this.worldObj, JJKFx.FX_TRANSFIG, this.posX, this.posY + 0.8D, this.posZ, 0, 0, 34,
                "mob.wither.shoot");
    }

    private void updateBoss() {
        float ratio = getMaxHealth() > 0.0F ? getHealth() / getMaxHealth() : 1.0F;
        int newPhase = ratio > 0.66F ? 1 : (ratio > 0.33F ? 2 : 3);
        if (newPhase == phase) return;
        phase = newPhase;
        this.dataWatcher.updateObject(23, Byte.valueOf((byte) phase));
        this.addPotionEffect(new PotionEffect(Potion.moveSpeed.id, 600, phase - 1));
        this.addPotionEffect(new PotionEffect(Potion.damageBoost.id, 600, phase - 1));
        for (int i = 0; i < phase; i++) {
            EntityCurse minion = JJKEntities.spawn(this.worldObj, this.posX + this.rand.nextDouble() * 4.0D - 2.0D,
                    this.posY, this.posZ + this.rand.nextDouble() * 4.0D - 2.0D, 1, false, "");
            if (minion != null) minion.setAttackTarget(getAttackTarget());
        }
        JJKFx.server(this.worldObj, JJKFx.FX_DOMAIN_START, this.posX, this.posY + 1.0D, this.posZ, 9.0D, 0, 0,
                "mob.wither.spawn");
        List<EntityPlayer> players = this.worldObj.playerEntities;
        for (int i = 0; i < players.size(); i++) {
            EntityPlayer p = players.get(i);
            if (p.getDistanceSqToEntity(this) > 900.0D) continue;
            p.addChatMessage(new ChatComponentText("[JJK] " + getCustomNameTag() + " entrou na fase " + phase + "!"));
        }
    }

    // ------------------------------------------------------------------ recompensas e dados

    @Override
    protected void dropFewItems(boolean hit, int looting) {
        int n = 1 + this.rand.nextInt(2 + looting);
        for (int i = 0; i < n; i++) {
            entityDropItem(new ItemStack(JJKItems.shard), 0.5F);
        }
        if (tier >= 2 && this.rand.nextFloat() < 0.25F + 0.1F * looting) {
            entityDropItem(new ItemStack(JJKItems.cursedObject, 1, tier >= 4 ? 2 : 1), 0.5F);
        }
        if (tier >= 4) {
            entityDropItem(new ItemStack(JJKItems.finger), 0.5F);
        }
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound c) {
        super.writeEntityToNBT(c);
        c.setInteger("JJKTier", getTier());
        c.setBoolean("JJKFriendly", isFriendly());
        c.setString("JJKOwner", getOwnerName());
        c.setInteger("JJKPhase", phase);
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound c) {
        super.readEntityFromNBT(c);
        setTier(c.getInteger("JJKTier"));
        setFriendly(c.getBoolean("JJKFriendly"), c.getString("JJKOwner"));
        phase = Math.max(1, c.getInteger("JJKPhase"));
        this.dataWatcher.updateObject(23, Byte.valueOf((byte) phase));
        ready = true;
    }

    @Override
    protected boolean isValidLightLevel() {
        return JJKConfig.naturalSpawns ? super.isValidLightLevel() : false;
    }
}
