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
import net.minecraft.util.DamageSource;
import net.minecraft.world.World;

import com.myname.mymodid.jjk.JJKFx;
import com.myname.mymodid.jjk.JJKItems;

/**
 * Feiticeiro jujutsu NPC. Usa tecnica amaldicoada a distancia, recua quando
 * esta com pouca vida e se cura com tecnica reversa. Pode ser aliado (friendly)
 * ou hostil.
 */
public class EntitySorcerer extends EntityMob {

    private boolean friendly;
    private int abilityTimer = 60;
    private int healCooldown;
    private boolean ready;
    private int grade = 2;

    public EntitySorcerer(World world) {
        this(world, false);
    }

    public EntitySorcerer(World world, boolean friendly) {
        super(world);
        this.friendly = friendly;
        this.experienceValue = 20;
        this.setSize(0.6F, 1.8F);
        this.dataWatcher.updateObject(20, Byte.valueOf((byte) (friendly ? 1 : 0)));
        setupAI(friendly);
    }

    @Override
    protected void entityInit() {
        super.entityInit();
        this.dataWatcher.addObject(20, Byte.valueOf((byte) 0));
        this.dataWatcher.addObject(21, "");
        this.dataWatcher.addObject(22, Byte.valueOf((byte) 2));
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        this.getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(30.0D);
        this.getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(0.30D);
        this.getEntityAttribute(SharedMonsterAttributes.attackDamage).setBaseValue(4.0D);
        this.getEntityAttribute(SharedMonsterAttributes.followRange).setBaseValue(32.0D);
    }

    private void setupAI(boolean ally) {
        this.tasks.addTask(1, new EntityAISwimming(this));
        if (ally) {
            this.tasks.addTask(2, new EntityAIAttackOnCollide(this, EntityMob.class, 1.1D, true));
        } else {
            this.tasks.addTask(2, new EntityAIAttackOnCollide(this, EntityPlayer.class, 1.1D, true));
        }
        this.tasks.addTask(3, new EntityAIWander(this, 1.0D));
        this.tasks.addTask(4, new EntityAIWatchClosest(this, EntityPlayer.class, 10.0F));
        this.tasks.addTask(5, new EntityAILookIdle(this));
        this.targetTasks.addTask(1, new EntityAIHurtByTarget(this, true));
        if (ally) {
            this.targetTasks.addTask(2, new EntityAINearestAttackableTarget(this, EntityMob.class, 0, false));
        } else {
            this.targetTasks.addTask(2, new EntityAINearestAttackableTarget(this, EntityPlayer.class, 0, true));
        }
    }

    public boolean isFriendly() {
        return this.dataWatcher.getWatchableObjectByte(20) == 1;
    }

    public void setFriendly(boolean f, String owner) {
        this.friendly = f;
        this.dataWatcher.updateObject(20, Byte.valueOf((byte) (f ? 1 : 0)));
        this.dataWatcher.updateObject(21, owner == null ? "" : owner);
    }

    public String getOwnerName() {
        return this.dataWatcher.getWatchableObjectString(21);
    }

    public void setGrade(int g) {
        this.grade = Math.max(0, Math.min(5, g));
        this.dataWatcher.updateObject(22, Byte.valueOf((byte) this.grade));
        double hp = 30.0D + this.grade * 20.0D;
        this.getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(hp);
        this.setHealth((float) hp);
        this.getEntityAttribute(SharedMonsterAttributes.attackDamage).setBaseValue(4.0D + this.grade * 2.0D);
        if (this.getCustomNameTag() == null || this.getCustomNameTag().length() == 0) {
            this.setCustomNameTag("Feiticeiro Jujutsu Grau " + (4 - Math.min(3, this.grade)));
        }
    }

    public int getGrade() {
        return this.dataWatcher.getWatchableObjectByte(22);
    }

    @Override
    public void setAttackTarget(EntityLivingBase target) {
        if (target instanceof EntityPlayer && isFriendly()) return;
        if (target instanceof EntitySorcerer && ((EntitySorcerer) target).isFriendly() == isFriendly()) return;
        super.setAttackTarget(target);
    }

    @Override
    public void onLivingUpdate() {
        super.onLivingUpdate();
        if (this.worldObj.isRemote) return;
        if (!ready) {
            ready = true;
            setGrade(this.grade);
        }
        if (abilityTimer > 0) abilityTimer--;
        if (healCooldown > 0) healCooldown--;

        EntityLivingBase target = getAttackTarget();
        if (target != null && (!target.isEntityAlive() || target.isDead)) {
            setAttackTarget(null);
            target = null;
        }

        if (getHealth() < getMaxHealth() * 0.45F && healCooldown <= 0) {
            this.heal(6.0F);
            healCooldown = 300;
            this.addPotionEffect(new PotionEffect(Potion.resistance.id, 60, 0));
            JJKFx.server(this.worldObj, JJKFx.FX_HEAL, this.posX, this.posY + 1.2D, this.posZ, 0, 0, 12,
                    "random.levelup");
        }

        if (target != null && abilityTimer <= 0) {
            double dist = getDistanceToEntity(target);
            if (dist > 4.0D && dist < 22.0D && canEntityBeSeen(target)) {
                float dmg = 3.0F + getGrade() * 2.0F;
                target.attackEntityFrom(DamageSource.causeMobDamage(this), dmg);
                JJKFx.server(this.worldObj, JJKFx.FX_CURSE_BOLT, this.posX, this.posY + 1.4D, this.posZ,
                        target.posX - this.posX, target.posZ - this.posZ, 14, "random.orb");
                abilityTimer = 80 - Math.min(40, getGrade() * 8);
            } else if (dist < 4.0D && this.rand.nextInt(4) == 0) {
                double dx = this.posX - target.posX;
                double dz = this.posZ - target.posZ;
                double len = Math.sqrt(dx * dx + dz * dz);
                if (len < 0.1D) len = 0.1D;
                this.motionX += dx / len * 0.8D;
                this.motionZ += dz / len * 0.8D;
                this.velocityChanged = true;
                abilityTimer = 40;
            }
        }

        if (isFriendly() && (target == null || target instanceof EntityPlayer)) {
            EntityLivingBase hostile = findHostile(24.0D);
            if (hostile != null) setAttackTarget(hostile);
        }
    }

    private EntityLivingBase findHostile(double range) {
        List<EntityLivingBase> list = this.worldObj.getEntitiesWithinAABB(EntityLivingBase.class,
                this.boundingBox.expand(range, 6.0D, range));
        EntityLivingBase best = null;
        double bestDist = range * range;
        for (int i = 0; i < list.size(); i++) {
            EntityLivingBase e = list.get(i);
            if (e == this || e instanceof EntityPlayer) continue;
            if (e instanceof EntitySorcerer && ((EntitySorcerer) e).isFriendly()) continue;
            if (!(e instanceof EntityMob)) continue;
            double dd = getDistanceSqToEntity(e);
            if (dd < bestDist) {
                bestDist = dd;
                best = e;
            }
        }
        return best;
    }

    @Override
    protected void dropFewItems(boolean hit, int looting) {
        entityDropItem(new ItemStack(JJKItems.shard, 1 + this.rand.nextInt(2 + looting)), 0.5F);
        if (this.rand.nextFloat() < 0.2F) {
            entityDropItem(new ItemStack(JJKItems.cursedObject, 1, 0), 0.5F);
        }
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound c) {
        super.writeEntityToNBT(c);
        c.setBoolean("JJKFriendly", isFriendly());
        c.setString("JJKOwner", getOwnerName());
        c.setInteger("JJKGrade", getGrade());
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound c) {
        super.readEntityFromNBT(c);
        setFriendly(c.getBoolean("JJKFriendly"), c.getString("JJKOwner"));
        setGrade(c.getInteger("JJKGrade"));
        ready = true;
    }
}
