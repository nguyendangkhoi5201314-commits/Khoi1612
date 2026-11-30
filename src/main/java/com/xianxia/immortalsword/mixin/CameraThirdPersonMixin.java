package com.xianxia.immortalsword.mixin;

import com.xianxia.immortalsword.cultivation.CultivationData;
import com.xianxia.immortalsword.cultivation.CultivationManager;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Camera.class)
public abstract class CameraThirdPersonMixin {
    @Shadow
    protected abstract void move(float distanceOffset, float verticalOffset, float horizontalOffset);

    @Unique
    private float immortalSword$smoothPullback = 0.0f;

    @Inject(method = "setup", at = @At("TAIL"))
    private void immortalSword$smoothSwordFlightCamera(BlockGetter level, Entity entity, boolean detached, boolean thirdPersonReverse, float partialTick, CallbackInfo ci) {
        if (!detached || !(entity instanceof Player player)) return;
        Minecraft mc = Minecraft.getInstance();
        CultivationData data = CultivationManager.getClientData(player.getUUID(), player == mc.player);

        float targetPullback = data.isSwordRiding() ? 1.35f : 0.0f;
        immortalSword$smoothPullback = Mth.lerp(0.12f, immortalSword$smoothPullback, targetPullback);

        if (immortalSword$smoothPullback > 0.01f) {
            // Pull third-person camera slightly back and higher for cinematic anime sword-riding view
            this.move(-immortalSword$smoothPullback, 0.25f * (immortalSword$smoothPullback / 1.35f), 0.0f);
        }
    }
}
