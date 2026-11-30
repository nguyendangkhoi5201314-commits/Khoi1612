package com.xianxia.immortalsword.client.particle;

import com.xianxia.immortalsword.config.ModConfig;
import com.xianxia.immortalsword.cultivation.CultivationData;
import com.xianxia.immortalsword.cultivation.CultivationManager;
import com.xianxia.immortalsword.cultivation.SwordType;
import net.minecraft.client.Minecraft;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class SpiritualParticleSpawner {

    public static void tickClientEffects(Minecraft client) {
        Level level = client.level;
        if (level == null) return;

        float density = ModConfig.get().particleDensity;
        if (density <= 0.01f) return;

        // Budget-friendly loop over visible players only (MacBook Air M2 optimized)
        for (Player player : level.players()) {
            if (client.player != null && player.distanceToSqr(client.player) > 48.0 * 48.0) {
                continue;
            }
            CultivationData data = CultivationManager.getClientData(player.getUUID(), player == client.player);
            SwordType sword = data.getActiveSword();
            DustParticleOptions primaryDust = new DustParticleOptions(sword.getPrimaryColor(), 0.85f);
            DustParticleOptions secondaryDust = new DustParticleOptions(sword.getSecondaryColor(), 0.7f);

            // Summoning / Dismissal burst ring
            if (data.getSummonAnimationTicks() == 19) {
                int burstCount = Math.max(8, (int) (24 * density));
                for (int i = 0; i < burstCount; i++) {
                    double angle = (Math.PI * 2.0 * i) / burstCount;
                    double vx = Math.cos(angle) * 0.25;
                    double vz = Math.sin(angle) * 0.25;
                    level.addParticle(primaryDust, player.getX(), player.getY() + 1.1, player.getZ(), vx, 0.06, vz);
                }
            }

            // Sword Riding wind & spiritual slipstream
            if (data.isSwordRiding()) {
                Vec3 vel = player.getDeltaMovement();
                if (vel.lengthSqr() > 0.02 || level.random.nextFloat() < 0.45f * density) {
                    double ox = (level.random.nextDouble() - 0.5) * 0.6;
                    double oz = (level.random.nextDouble() - 0.5) * 0.6;
                    level.addParticle(primaryDust, player.getX() + ox, player.getY() + 0.08, player.getZ() + oz, -vel.x * 0.2, 0.01, -vel.z * 0.2);
                    if (level.random.nextFloat() < 0.35f * density) {
                        level.addParticle(ParticleTypes.CLOUD, player.getX() + ox, player.getY() + 0.05, player.getZ() + oz, -vel.x * 0.15, 0.0, -vel.z * 0.15);
                    }
                }
            }

            // Sword Domain ambient rising runes & spirit motes
            if (data.isSwordDomainActive() && level.random.nextFloat() < 0.75f * density) {
                double angle = level.random.nextDouble() * Math.PI * 2.0;
                double rad = 2.0 + level.random.nextDouble() * 9.5;
                double px = player.getX() + Math.cos(angle) * rad;
                double pz = player.getZ() + Math.sin(angle) * rad;
                level.addParticle(secondaryDust, px, player.getY() + 0.15, pz, 0.0, 0.12, 0.0);
                if (level.random.nextFloat() < 0.35f) {
                    level.addParticle(ParticleTypes.ENCHANT, px, player.getY() + 0.4, pz, 0.0, 0.25, 0.0);
                }
            }
        }
    }
}
