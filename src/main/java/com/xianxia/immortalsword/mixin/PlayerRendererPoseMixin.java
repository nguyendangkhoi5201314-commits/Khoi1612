package com.xianxia.immortalsword.mixin;

import com.xianxia.immortalsword.cultivation.CultivationData;
import com.xianxia.immortalsword.cultivation.CultivationManager;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HumanoidModel.class)
public abstract class PlayerRendererPoseMixin<T extends HumanoidRenderState> {

    @Inject(method = "setupAnim(Lnet/minecraft/client/renderer/entity/state/HumanoidRenderState;)V", at = @At("TAIL"))
    private void immortalSword$applySwordRidingPose(T state, CallbackInfo ci) {
        if (!(state instanceof AvatarRenderState avatarState)) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) return;

        Entity entity = mc.level.getEntity(avatarState.id);
        if (!(entity instanceof Player player)) return;

        CultivationData data = CultivationManager.getClientData(player.getUUID(), player == mc.player);
        if (!data.isSwordRiding()) return;

        HumanoidModel<?> model = (HumanoidModel<?>) (Object) this;

        model.body.yRot = -0.45f;
        model.head.yRot += 0.35f;

        model.rightLeg.xRot = -0.32f;
        model.rightLeg.zRot = 0.14f;
        model.rightLeg.yRot = -0.25f;

        model.leftLeg.xRot = 0.34f;
        model.leftLeg.zRot = -0.18f;
        model.leftLeg.yRot = 0.25f;

        model.rightArm.xRot = -1.15f;
        model.rightArm.yRot = -0.45f;
        model.rightArm.zRot = -0.15f;

        float subtleWave = Mth.sin(avatarState.ageInTicks * 0.12f) * 0.05f;
        model.leftArm.xRot = 0.45f + subtleWave;
        model.leftArm.yRot = 0.35f;
        model.leftArm.zRot = -0.42f;
    }
}
