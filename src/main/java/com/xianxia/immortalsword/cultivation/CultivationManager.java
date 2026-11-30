package com.xianxia.immortalsword.cultivation;

import com.xianxia.immortalsword.config.ModConfig;
import com.xianxia.immortalsword.entity.FlyingSwordEntity;
import com.xianxia.immortalsword.entity.ModEntities;
import com.xianxia.immortalsword.entity.SwordProjectileEntity;
import com.xianxia.immortalsword.network.ModNetworking;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class CultivationManager {
    private static final Map<UUID, CultivationData> SERVER_DATA = new ConcurrentHashMap<>();
    private static final CultivationData CLIENT_LOCAL_DATA = new CultivationData();
    private static final Map<UUID, CultivationData> CLIENT_REMOTE_DATA = new ConcurrentHashMap<>();

    public static CultivationData getServerData(UUID playerId) {
        return SERVER_DATA.computeIfAbsent(playerId, id -> new CultivationData());
    }

    public static CultivationData getClientData(UUID playerId, boolean isLocal) {
        if (isLocal) return CLIENT_LOCAL_DATA;
        return CLIENT_REMOTE_DATA.computeIfAbsent(playerId, id -> new CultivationData());
    }

    public static void onPlayerJoin(ServerPlayer player) {
        CultivationData data = getServerData(player.getUUID());
        data.setSwordCount(Math.min(data.getSwordCount(), ModConfig.get().maxFloatingSwords));
        ModNetworking.syncToTrackingAndSelf(player, data);
    }

    public static void onPlayerDisconnect(UUID playerId) {
        SERVER_DATA.remove(playerId);
    }

    public static void onServerTick(MinecraftServer server) {
        int tickCount = server.getTickCount();
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            CultivationData data = getServerData(player.getUUID());
            data.tickTimers();

            // Passive Spiritual Qi regeneration
            float regen = data.isSwordDomainActive() ? 0.55f : 0.25f;
            data.regenerateQi(regen);

            // Sword Riding upkeep
            if (data.isSwordRiding()) {
                player.fallDistance = 0.0f;
                if (!player.isCreative() && !player.isSpectator()) {
                    if (!data.consumeQi(0.06f)) {
                        data.setSwordRiding(false);
                        player.displayClientMessage(
                            Component.literal("Spiritual Qi depleted — descending from sword flight.").withColor(0xFF9F1C),
                            true
                        );
                    }
                }
            }

            // Sword Shield active barrier logic (deflects projectiles & pushes hostiles)
            if (data.isSwordShieldActive()) {
                tickSwordShield(player, data, tickCount);
            }

            // Sword Domain active aura logic (12-block radius spiritual suppression & auto-slashes)
            if (data.isSwordDomainActive()) {
                tickSwordDomain(player, data, tickCount);
            }

            // Periodic sync every 10 ticks for Qi/flight orientation, or immediate sync when state changes
            if (data.isDirty() || (tickCount % 10 == 0 && (data.areSwordsSummoned() || data.isSwordRiding() || data.getSpiritualQi() < data.getMaxSpiritualQi()))) {
                ModNetworking.syncToTrackingAndSelf(player, data);
                data.clearDirty();
            }
        }
    }

    private static void tickSwordShield(ServerPlayer player, CultivationData data, int tick) {
        ServerLevel level = player.serverLevel();
        AABB box = player.getBoundingBox().inflate(2.8);

        for (Projectile proj : level.getEntitiesOfClass(Projectile.class, box, p -> p.getOwner() != player)) {
            Vec3 away = proj.position().subtract(player.position()).normalize().scale(1.1);
            proj.setDeltaMovement(away);
            proj.hurtMarked = true;
            level.playSound(null, player.blockPosition(), SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 0.7f, 1.6f);
        }

        if (tick % 10 == 0) {
            for (LivingEntity target : level.getEntitiesOfClass(LivingEntity.class, box, e -> e != player && e instanceof Enemy)) {
                Vec3 push = target.position().subtract(player.position()).normalize().scale(0.65);
                target.push(push.x, 0.2, push.z);
                target.hurt(level.damageSources().magic(), data.getActiveSword().getBaseDamage() * 0.35f);
            }
        }
    }

    private static void tickSwordDomain(ServerPlayer player, CultivationData data, int tick) {
        if (tick % 15 != 0) return;
        ServerLevel level = player.serverLevel();
        AABB domainBox = player.getBoundingBox().inflate(12.0);
        List<LivingEntity> enemies = level.getEntitiesOfClass(
            LivingEntity.class, domainBox, e -> e != player && e.isAlive() && e instanceof Enemy
        );

        int strikes = 0;
        for (LivingEntity enemy : enemies) {
            if (strikes >= 3) break;
            enemy.hurt(level.damageSources().magic(), data.getActiveSword().getBaseDamage() * 0.6f);
            enemy.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 25, 1, false, false));
            strikes++;
        }
        if (strikes > 0) {
            level.playSound(null, player.blockPosition(), SoundEvents.TRIDENT_THROW.value(), SoundSource.PLAYERS, 0.5f, 1.8f);
        }
    }

    public static void handleToggleSummon(ServerPlayer player) {
        CultivationData data = getServerData(player.getUUID());
        boolean next = !data.areSwordsSummoned();
        if (!next && data.isSwordRiding()) {
            data.setSwordRiding(false);
        }
        data.setSwordsSummoned(next);
        player.serverLevel().playSound(
            null, player.blockPosition(),
            next ? SoundEvents.BEACON_ACTIVATE : SoundEvents.BEACON_DEACTIVATE,
            SoundSource.PLAYERS, 0.65f, next ? 1.55f : 1.25f
        );
        player.displayClientMessage(
            Component.literal(next
                ? "Summoned " + data.getSwordCount() + "x " + data.getActiveSword().getDisplayName()
                : "Dismissed flying swords into Sea of Consciousness."
            ).withColor(data.getActiveSword().getPrimaryColor()),
            true
        );
        ModNetworking.syncToTrackingAndSelf(player, data);
    }

    public static void handleToggleRiding(ServerPlayer player) {
        CultivationData data = getServerData(player.getUUID());
        boolean next = !data.isSwordRiding();
        if (next && !player.isCreative() && data.getSpiritualQi() < 10.0f) {
            player.displayClientMessage(
                Component.literal("Insufficient Spiritual Qi to mount flying sword!").withColor(0xFF595E),
                true
            );
            return;
        }
        data.setSwordRiding(next);
        player.fallDistance = 0.0f;
        if (next) {
            player.push(0.0, 0.45, 0.0);
            player.hurtMarked = true;
        }
        player.serverLevel().playSound(
            null, player.blockPosition(),
            SoundEvents.ENDER_DRAGON_FLAP,
            SoundSource.PLAYERS, 0.7f, next ? 1.7f : 1.1f
        );
        player.displayClientMessage(
            Component.literal(next ? "Sword Flight Engaged — 御剑飞行" : "Sword Flight Disengaged")
                .withColor(data.getActiveSword().getPrimaryColor()),
            true
        );
        ModNetworking.syncToTrackingAndSelf(player, data);
    }

    public static void handleCycleFormation(ServerPlayer player) {
        CultivationData data = getServerData(player.getUUID());
        data.setFormation(data.getFormation().next());
        player.serverLevel().playSound(null, player.blockPosition(), SoundEvents.AMETHYST_CLUSTER_STEP, SoundSource.PLAYERS, 0.8f, 1.5f);
        player.displayClientMessage(
            Component.literal("Formation: " + data.getFormation().getDisplayName()).withColor(data.getActiveSword().getSecondaryColor()),
            true
        );
        ModNetworking.syncToTrackingAndSelf(player, data);
    }

    public static void handleCycleCount(ServerPlayer player) {
        CultivationData data = getServerData(player.getUUID());
        data.cycleSwordCount(ModConfig.get().maxFloatingSwords);
        player.serverLevel().playSound(null, player.blockPosition(), SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.PLAYERS, 0.7f, 1.4f);
        player.displayClientMessage(
            Component.literal("Floating Swords: " + data.getSwordCount()).withColor(data.getActiveSword().getPrimaryColor()),
            true
        );
        ModNetworking.syncToTrackingAndSelf(player, data);
    }

    public static void handleCastSkill(ServerPlayer player, SkillType skill) {
        CultivationData data = getServerData(player.getUUID());
        if (data.isOnCooldown(skill)) {
            float sec = data.getCooldownRemaining(skill) / 20.0f;
            player.displayClientMessage(
                Component.literal(skill.getDisplayName() + " recharging (" + String.format("%.1f", sec) + "s)").withColor(0xADB5BD),
                true
            );
            return;
        }

        if (!player.isCreative() && !data.consumeQi(skill.getQiCost())) {
            player.displayClientMessage(
                Component.literal("Not enough Spiritual Qi for " + skill.getDisplayName() + "!").withColor(0xFF595E),
                true
            );
            return;
        }

        data.setCooldown(skill, skill.getCooldownTicks());
        if (!data.areSwordsSummoned()) {
            data.setSwordsSummoned(true);
        }

        ServerLevel level = player.serverLevel();
        SwordType sword = data.getActiveSword();
        Vec3 look = player.getLookAngle().normalize();
        Vec3 eyePos = player.getEyePosition();

        switch (skill) {
            case SWORD_QI -> {
                SwordProjectileEntity qi = new SwordProjectileEntity(ModEntities.SWORD_PROJECTILE, level);
                qi.initProjectile(player, SkillType.SWORD_QI, sword, 0.0f, 9.0f);
                qi.setPos(eyePos.add(look.scale(1.1)));
                qi.shoot(look.x, look.y, look.z, 2.4f, 0.5f);
                level.addFreshEntity(qi);
                level.playSound(null, player.blockPosition(), SoundEvents.TRIDENT_THROW.value(), SoundSource.PLAYERS, 0.9f, 1.6f);
            }
            case SWORD_SLASH -> {
                SwordProjectileEntity slash = new SwordProjectileEntity(ModEntities.SWORD_PROJECTILE, level);
                float rollAngle = (level.random.nextFloat() - 0.5f) * 65.0f;
                slash.initProjectile(player, SkillType.SWORD_SLASH, sword, rollAngle, sword.getBaseDamage() * 1.45f);
                slash.setPos(eyePos.add(look.scale(1.3)));
                slash.shoot(look.x, look.y, look.z, 2.1f, 0.2f);
                level.addFreshEntity(slash);
                level.playSound(null, player.blockPosition(), SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.PLAYERS, 1.0f, 0.75f);
            }
            case SWORD_RAIN -> {
                Vec3 targetCenter = findAimPoint(player, 22.0);
                int count = Math.max(6, data.getSwordCount() * 2);
                for (int i = 0; i < count; i++) {
                    double angle = (Math.PI * 2.0 * i) / count + level.random.nextDouble() * 0.4;
                    double radius = 0.6 + level.random.nextDouble() * 3.8;
                    double spawnX = targetCenter.x + Math.cos(angle) * radius;
                    double spawnY = targetCenter.y + 11.0 + (i * 0.75);
                    double spawnZ = targetCenter.z + Math.sin(angle) * radius;

                    FlyingSwordEntity rainSword = new FlyingSwordEntity(ModEntities.FLYING_SWORD, level);
                    rainSword.configureRainSword(player, sword, spawnX, spawnY, spawnZ, targetCenter);
                    level.addFreshEntity(rainSword);
                }
                level.playSound(null, player.blockPosition(), SoundEvents.ILLUSIONER_CAST_SPELL, SoundSource.PLAYERS, 1.0f, 1.4f);
            }
            case SWORD_SHIELD -> {
                data.setSwordShieldTicks(160);
                player.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 160, 1, false, false));
                level.playSound(null, player.blockPosition(), SoundEvents.BEACON_POWER_SELECT, SoundSource.PLAYERS, 0.9f, 1.5f);
            }
            case SWORD_DOMAIN -> {
                data.setSwordDomainTicks(220);
                level.playSound(null, player.blockPosition(), SoundEvents.END_PORTAL_SPAWN, SoundSource.PLAYERS, 0.65f, 1.65f);
            }
            case INSTANT_SWORD_STEP -> {
                Vec3 dash = look.scale(2.35 * sword.getFlightSpeedMultiplier());
                player.setDeltaMovement(dash.x, Math.max(dash.y, 0.18), dash.z);
                player.hurtMarked = true;
                player.fallDistance = 0.0f;
                level.playSound(null, player.blockPosition(), SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 0.8f, 1.55f);
            }
            case FLYING_SWORD_FORMATION -> {
                List<LivingEntity> targets = level.getEntitiesOfClass(
                    LivingEntity.class,
                    player.getBoundingBox().inflate(20.0),
                    e -> e != player && e.isAlive() && e instanceof Enemy
                );
                targets.sort(Comparator.comparingDouble(e -> e.distanceToSqr(player)));

                int count = data.getSwordCount();
                for (int i = 0; i < count; i++) {
                    LivingEntity assigned = targets.isEmpty() ? null : targets.get(i % targets.size());
                    FlyingSwordEntity combatSword = new FlyingSwordEntity(ModEntities.FLYING_SWORD, level);
                    combatSword.configureCombatSword(player, sword, i, count, assigned);
                    level.addFreshEntity(combatSword);
                }
                level.playSound(null, player.blockPosition(), SoundEvents.TRIDENT_RIPTIDE_3.value(), SoundSource.PLAYERS, 0.9f, 1.4f);
            }
            case SPATIAL_RIFT -> {
                Vec3 riftPos = eyePos.add(look.scale(4.5));
                SwordProjectileEntity rift = new SwordProjectileEntity(ModEntities.SWORD_PROJECTILE, level);
                rift.initProjectile(player, SkillType.SPATIAL_RIFT, sword, 22.0f, sword.getBaseDamage() * 1.8f);
                rift.setPos(riftPos);
                rift.setYRot(player.getYRot());
                rift.setXRot(player.getXRot());
                level.addFreshEntity(rift);
                level.playSound(null, player.blockPosition(), SoundEvents.GLASS_BREAK, SoundSource.PLAYERS, 1.0f, 0.55f);
            }
        }

        player.displayClientMessage(
            Component.literal("✦ " + skill.getDisplayName() + " ✦").withColor(sword.getPrimaryColor()),
            true
        );
        ModNetworking.syncToTrackingAndSelf(player, data);
    }

    private static Vec3 findAimPoint(ServerPlayer player, double maxDist) {
        Vec3 start = player.getEyePosition();
        Vec3 dir = player.getLookAngle().normalize();
        var hit = player.pick(maxDist, 0.0f, false);
        if (hit != null) {
            return hit.getLocation();
        }
        return start.add(dir.scale(maxDist));
    }
}
