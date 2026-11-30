package com.xianxia.immortalsword.entity;

import com.xianxia.immortalsword.cultivation.SkillType;
import com.xianxia.immortalsword.cultivation.SwordType;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public class SwordProjectileEntity extends Projectile {
    private static final EntityDataAccessor<Integer> DATA_SKILL =
        SynchedEntityData.defineId(SwordProjectileEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DATA_SWORD =
        SynchedEntityData.defineId(SwordProjectileEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Float> DATA_ROLL =
        SynchedEntityData.defineId(SwordProjectileEntity.class, EntityDataSerializers.FLOAT);

    private float damage = 10.0f;
    private int lifeTicks = 0;
    private int maxLife = 45;
    private final Set<UUID> hitEntities = new HashSet<>();

    public SwordProjectileEntity(EntityType<? extends SwordProjectileEntity> type, Level level) {
        super(type, level);
        this.noPhysics = true;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(DATA_SKILL, SkillType.SWORD_QI.ordinal());
        builder.define(DATA_SWORD, SwordType.ANCIENT_IMMORTAL.ordinal());
        builder.define(DATA_ROLL, 0.0f);
    }

    public void initProjectile(Player owner, SkillType skill, SwordType sword, float rollDegrees, float damage) {
        setOwner(owner);
        this.entityData.set(DATA_SKILL, skill.ordinal());
        this.entityData.set(DATA_SWORD, sword.ordinal());
        this.entityData.set(DATA_ROLL, rollDegrees);
        this.damage = damage;
        this.maxLife = (skill == SkillType.SPATIAL_RIFT) ? 70 : 42;
    }

    public SkillType getSkillType() {
        return SkillType.byOrdinal(this.entityData.get(DATA_SKILL));
    }

    public SwordType getSwordType() {
        return SwordType.byOrdinal(this.entityData.get(DATA_SWORD));
    }

    public float getRollDegrees() {
        return this.entityData.get(DATA_ROLL);
    }

    public int getLifeTicks() {
        return lifeTicks;
    }

    @Override
    public void tick() {
        super.tick();
        this.lifeTicks++;

        SkillType skill = getSkillType();
        if (skill != SkillType.SPATIAL_RIFT) {
            Vec3 vel = getDeltaMovement();
            setPos(getX() + vel.x, getY() + vel.y, getZ() + vel.z);
            if (vel.lengthSqr() > 1.0E-4) {
                double horiz = Math.sqrt(vel.x * vel.x + vel.z * vel.z);
                setYRot((float) (Math.atan2(vel.z, vel.x) * (180.0 / Math.PI)) - 90.0f);
                setXRot((float) -(Math.atan2(vel.y, horiz) * (180.0 / Math.PI)));
            }
        }

        if (!level().isClientSide() && level() instanceof ServerLevel serverLevel) {
            if (lifeTicks > maxLife) {
                discard();
                return;
            }

            double inflate = switch (skill) {
                case SWORD_SLASH -> 2.1;
                case SPATIAL_RIFT -> 3.4;
                default -> 1.15;
            };

            AABB box = getBoundingBox().inflate(inflate);
            for (LivingEntity target : serverLevel.getEntitiesOfClass(LivingEntity.class, box, e -> e != getOwner() && e.isAlive())) {
                if (skill == SkillType.SPATIAL_RIFT) {
                    Vec3 pull = position().subtract(target.position()).normalize().scale(0.28);
                    target.push(pull.x, 0.08, pull.z);
                    if (lifeTicks % 10 == 0) {
                        target.hurtServer(serverLevel, serverLevel.damageSources().magic(), damage * 0.45f);
                    }
                } else if (hitEntities.add(target.getUUID())) {
                    target.hurtServer(serverLevel, serverLevel.damageSources().magic(), damage);
                    if (getSwordType() == SwordType.FROST_SPIRIT) {
                        target.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 50, 1));
                    }
                }
            }
        }
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        this.lifeTicks = input.getIntOr("Life", 0);
        this.damage = input.getFloatOr("Damage", 10.0f);
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        output.putInt("Life", this.lifeTicks);
        output.putFloat("Damage", this.damage);
    }
}
