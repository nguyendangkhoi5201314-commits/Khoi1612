package com.xianxia.immortalsword.flight;

import com.xianxia.immortalsword.config.ModConfig;
import com.xianxia.immortalsword.cultivation.CultivationData;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

public class SwordFlightController {
    private static float smoothedRoll = 0.0f;
    private static float smoothedPitch = 0.0f;
    private static float prevYaw = 0.0f;

    public static void applySwordFlightPhysics(Player player, CultivationData data) {
        player.fallDistance = 0.0f;

        float speedMult = data.getActiveSword().getFlightSpeedMultiplier() * ModConfig.get().swordFlightSpeed;
        float maxSpeed = 1.35f * speedMult;
        float accel = 0.095f * speedMult;

        float yawRad = player.getYRot() * Mth.DEG_TO_RAD;
        float pitchRad = player.getXRot() * Mth.DEG_TO_RAD;

        // Forward direction follows player look vector in 3D space (smooth anime sword flight)
        Vec3 forward = new Vec3(
            -Mth.sin(yawRad) * Mth.cos(pitchRad),
            -Mth.sin(pitchRad),
            Mth.cos(yawRad) * Mth.cos(pitchRad)
        ).normalize();

        Vec3 right = new Vec3(-Mth.cos(yawRad), 0.0, -Mth.sin(yawRad)).normalize();

        double forwardInput = player.zza; // W / S
        double strafeInput = player.xxa;  // A / D
        double verticalInput = 0.0;

        if (player.jumping) {
            verticalInput += 1.0; // Space to ascend
        }
        if (player.isShiftKeyDown()) {
            verticalInput -= 1.0; // Shift to descend
        }

        Vec3 thrust = Vec3.ZERO;
        if (Math.abs(forwardInput) > 0.01) {
            thrust = thrust.add(forward.scale(forwardInput));
        }
        if (Math.abs(strafeInput) > 0.01) {
            thrust = thrust.add(right.scale(-strafeInput * 0.75));
        }
        if (Math.abs(verticalInput) > 0.01) {
            thrust = thrust.add(0.0, verticalInput * 0.85, 0.0);
        }

        Vec3 vel = player.getDeltaMovement();
        if (thrust.lengthSqr() > 1.0E-4) {
            Vec3 normalizedThrust = thrust.normalize().scale(accel);
            vel = vel.add(normalizedThrust);
            if (vel.length() > maxSpeed) {
                vel = vel.normalize().scale(maxSpeed);
            }
        } else {
            // Smooth aerodynamic spiritual drag when hovering
            vel = vel.scale(0.89);
            if (vel.lengthSqr() < 1.0E-5) {
                vel = Vec3.ZERO;
            }
        }

        player.setDeltaMovement(vel);

        if (player.level().isClientSide()) {
            float yawDelta = Mth.wrapDegrees(player.getYRot() - prevYaw);
            prevYaw = player.getYRot();

            float targetRoll = Mth.clamp((-yawDelta * 2.2f) + ((float) strafeInput * 24.0f), -42.0f, 42.0f);
            float targetPitch = Mth.clamp((float) (-vel.y * 32.0), -35.0f, 35.0f);

            smoothedRoll = Mth.lerp(0.18f, smoothedRoll, targetRoll);
            smoothedPitch = Mth.lerp(0.18f, smoothedPitch, targetPitch);

            data.setFlightRoll(smoothedRoll);
            data.setFlightPitch(smoothedPitch);
        }
    }

    public static float getClientRoll() {
        return smoothedRoll;
    }

    public static float getClientPitch() {
        return smoothedPitch;
    }
}
