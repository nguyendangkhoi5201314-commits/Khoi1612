package com.xianxia.immortalsword.entity;

import com.xianxia.immortalsword.cultivation.SwordType;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.UUID;

public class FlyingSwordEntity extends Entity {
    public enum Mode {
        CIRCLING_AND_STRIKE,
        RECALLING,
        SWORD_RAIN
    }

    private static final EntityDataAccessor<Integer> DATA_SWORD_TYPE =
        SynchedEntityData.defineId(FlyingSwordEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DATA_MODE =
        SynchedEntityData.defineId(FlyingSwordEntity.class, EntityDataSerializers.INT);

    private UUID ownerUUID;
    private int targetEntityId = -1;
    private int formationIndex = 0;
    private int formationTotal = 1;
    private int ageTicks = 0;
    private int maxLifetime = 110;
    private Vec3 rainTarget = Vec3.ZERO;

    // Fixed-capacity trail history for smooth ribbon rendering without GC churn
    public final Deque<Vec3> clientTrail = new ArrayDeque<>(14);

    public FlyingSwordEntity(EntityType<? extends FlyingSwordEntity> type, Level level) {
        super(type, level);
        this.noPhysics = true;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(DATA_SWORD_TYPE, SwordType.ANCIENT_IMMORTAL.ordinal());
        builder.define(DATA_MODE, Mode.CIRCLING_AND_STRIKE.ordinal());
    }

    public void configureCombatSword(Player owner, SwordType sword, int index, int total, LivingEntity target) {
        this.ownerUUID = owner.getUUID();
        this.formationIndex = index;
        this.formationTotal = Math.max(1, total);
        this.targetEntityId = target != null ? target.getId() : -1;
        this.maxLifetime = 110;
        setSwordType(sword);
        setMode(Mode.CIRCLING_AND_STRIKE);

        double angle = (Math.PI * 2.0 * index) / this.formationTotal;
        Vec3 start = owner.position().add(Math.cos(angle) * 1.8, 1.5, Math.sin(angle) * 1.8);
        setPos(start);
    }

    public void configureRainSword(Player owner, SwordType sword, double x, double y, double z, Vec3 impactTarget) {
        this.ownerUUID = owner.getUUID();
        this.rainTarget = impactTarget;
        this.maxLifetime = 65;
        setSwordType(sword);
        setMode(Mode.SWORD_RAIN);
        setPos(x, y, z);
        setXRot(90.0f);
    }

    public SwordType getSwordType() {
        return SwordType.byOrdinal(this.entityData.get(DATA_SWORD_TYPE));
    }

    public void setSwordType(SwordType type) {
        this.entityData.set(DATA_SWORD_TYPE, type.ordinal());
    }

    public Mode getMode() {
        int ord = this.entityData.get(DATA_MODE);
        Mode[] values = Mode.values();
        return (ord >= 0 && ord < values.length) ? values[ord] : Mode.CIRCLING_AND_STRIKE;
    }

    public void setMode(Mode mode) {
        this.entityData.set(DATA_MODE, mode.ordinal());
    }

    @Override
    public void tick() {
        super.tick();
        this.ageTicks++;

        if (level().isClientSide()) {
            if (clientTrail.size() >= 12) {
                clientTrail.pollFirst();
            }
            clientTrail.addLast(this.position());
        }

        if (level().isClientSide()) {
            Vec3 vel = getDeltaMovement();
            if (vel.lengthSqr() > 1.0E-4) {
                updateOrientationFromVelocity(vel);
            }
            setPos(getX() + vel.x, getY() + vel.y, getZ() + vel.z);
            return;
        }

        Player owner = ownerUUID != null ? level().getPlayerByUUID(ownerUUID) : null;
        if (owner == null || !owner.isAlive() || ageTicks > maxLifetime) {
            discard();
            return;
        }

        Mode mode = getMode();
        if (mode == Mode.SWORD_RAIN) {
            tickSwordRain(owner);
        } else if (mode == Mode.CIRCLING_AND_STRIKE) {
            tickCombatSword(owner);
        } else {
            tickRecall(owner);
        }
    }

    private void tickSwordRain(Player owner) {
        Vec3 toTarget = rainTarget.subtract(position());
        double dist = toTarget.length();
        Vec3 vel = toTarget.normalize().scale(1.65);
        setDeltaMovement(vel);
        updateOrientationFromVelocity(vel);
        setPos(getX() + vel.x, getY() + vel.y, getZ() + vel.z);

        if (dist < 1.35 || ageTicks > 45) {
            if (level() instanceof ServerLevel serverLevel) {
                AABB hitBox = new AABB(position(), position()).inflate(2.2);
                SwordType sword = getSwordType();
                for (LivingEntity e : serverLevel.getEntitiesOfClass(LivingEntity.class, hitBox, ent -> ent != owner && ent.isAlive())) {
                    e.hurt(serverLevel.damageSources().playerAttack(owner), sword.getBaseDamage() * 0.85f);
                    if (sword == SwordType.FROST_SPIRIT) {
                        e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 50, 2));
                    }
                }
                serverLevel.playSound(null, blockPosition(), SoundEvents.ANVIL_LAND, SoundSource.PLAYERS, 0.25f, 1.9f);
            }
            discard();
        }
    }

    private void tickCombatSword(Player owner) {
        Entity target = targetEntityId >= 0 ? level().getEntity(targetEntityId) : null;
        if (!(target instanceof LivingEntity living) || !living.isAlive()) {
            // Forward lance strike then recall
            if (ageTicks < 28) {
                Vec3 forward = owner.getLookAngle().normalize().scale(1.45);
                setDeltaMovement(forward);
                updateOrientationFromVelocity(forward);
                setPos(getX() + forward.x, getY() + forward.y, getZ() + forward.z);
                damageAlongPath(owner, 1.2);
            } else {
                setMode(Mode.RECALLING);
            }
            return;
        }

        if (ageTicks < 35) {
            // Phase 1: Rapidly circle around the enemy target
            double orbitAngle = (ageTicks * 0.38) + ((Math.PI * 2.0 * formationIndex) / formationTotal);
            double radius = 2.4;
            Vec3 desired = living.position().add(
                Math.cos(orbitAngle) * radius,
                living.getBbHeight() * 0.65 + Math.sin(ageTicks * 0.2 + formationIndex) * 0.35,
                Math.sin(orbitAngle) * radius
            );
            Vec3 step = desired.subtract(position()).scale(0.35);
            setDeltaMovement(step);
            updateOrientationFromVelocity(step);
            setPos(getX() + step.x, getY() + step.y, getZ() + step.z);
        } else if (ageTicks < 68) {
            // Phase 2: Converging piercing strikes through target
            Vec3 targetCenter = living.position().add(0, living.getBbHeight() * 0.5, 0);
            Vec3 toTarget = targetCenter.subtract(position());
            double dist = toTarget.length();
            Vec3 vel = toTarget.normalize().scale(1.65);
            setDeltaMovement(vel);
            updateOrientationFromVelocity(vel);
            setPos(getX() + vel.x, getY() + vel.y, getZ() + vel.z);

            if (dist < 1.35) {
                damageAlongPath(owner, 1.4);
                setMode(Mode.RECALLING);
            }
        } else {
            setMode(Mode.RECALLING);
        }
    }

    private void tickRecall(Player owner) {
        Vec3 anchor = owner.position().add(0.0, 1.4, 0.0);
        Vec3 toOwner = anchor.subtract(position());
        double dist = toOwner.length();
        if (dist < 1.25 || ageTicks >= maxLifetime - 2) {
            discard();
            return;
        }
        Vec3 vel = toOwner.normalize().scale(Math.min(1.85, 0.65 + dist * 0.14));
        setDeltaMovement(vel);
        updateOrientationFromVelocity(vel);
        setPos(getX() + vel.x, getY() + vel.y, getZ() + vel.z);
    }

    private void damageAlongPath(Player owner, double radius) {
        if (!(level() instanceof ServerLevel serverLevel)) return;
        SwordType sword = getSwordType();
        AABB box = getBoundingBox().inflate(radius);
        for (LivingEntity hit : serverLevel.getEntitiesOfClass(LivingEntity.class, box, e -> e != owner && e.isAlive())) {
            hit.hurt(serverLevel.damageSources().playerAttack(owner), sword.getBaseDamage());
            if (sword == SwordType.FROST_SPIRIT) {
                hit.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 40, 1));
            }
        }
    }

    private void updateOrientationFromVelocity(Vec3 vel) {
        double horiz = Math.sqrt(vel.x * vel.x + vel.z * vel.z);
        float yaw = (float) (Math.atan2(vel.z, vel.x) * (180.0 / Math.PI)) - 90.0f;
        float pitch = (float) -(Math.atan2(vel.y, horiz) * (180.0 / Math.PI));
        setYRot(yaw);
        setXRot(pitch);
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        this.ageTicks = tag.getInt("Age");
        setSwordType(SwordType.byOrdinal(tag.getInt("SwordType")));
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        tag.putInt("Age", this.ageTicks);
        tag.putInt("SwordType", getSwordType().ordinal());
    }
}
