package com.xianxia.immortalsword.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.xianxia.immortalsword.cultivation.SwordType;
import com.xianxia.immortalsword.entity.FlyingSwordEntity;
import com.xianxia.immortalsword.item.ModItems;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.state.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayDeque;
import java.util.Deque;

public class FlyingSwordEntityRenderer extends EntityRenderer<FlyingSwordEntity, FlyingSwordEntityRenderer.FlyingSwordState> {
    private final ItemModelResolver itemModelResolver;

    public FlyingSwordEntityRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.itemModelResolver = context.getItemModelResolver();
    }

    @Override
    public FlyingSwordState createRenderState() {
        return new FlyingSwordState();
    }

    @Override
    public void extractRenderState(FlyingSwordEntity entity, FlyingSwordState state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.swordType = entity.getSwordType();
        state.yaw = entity.getYRot();
        state.pitch = entity.getXRot();
        state.entityPos = entity.position();
        state.trailPoints.clear();
        state.trailPoints.addAll(entity.clientTrail);
        ItemStack stack = new ItemStack(ModItems.SWORD_ITEMS.get(state.swordType));
        this.itemModelResolver.updateForTopItem(
            state.itemState, stack, ItemDisplayContext.FIXED, entity.level(), null, entity.getId()
        );
    }

    @Override
    public void submit(FlyingSwordState state, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, CameraRenderState cameraRenderState) {
        SwordTrailRenderer.submitTrail(
            poseStack, submitNodeCollector, state.trailPoints, state.entityPos, state.swordType, 0.14f
        );

        poseStack.pushPose();
        poseStack.translate(0.0, 0.25, 0.0);
        poseStack.mulPose(Axis.YP.rotationDegrees(-state.yaw));
        poseStack.mulPose(Axis.XP.rotationDegrees(state.pitch + 90.0f));
        poseStack.mulPose(Axis.ZP.rotationDegrees(-45.0f));
        poseStack.scale(1.25f, 1.25f, 1.25f);

        state.itemState.submit(
            poseStack, submitNodeCollector, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, 0
        );
        poseStack.popPose();
        super.submit(state, poseStack, submitNodeCollector, cameraRenderState);
    }

    public static class FlyingSwordState extends EntityRenderState {
        public SwordType swordType = SwordType.ANCIENT_IMMORTAL;
        public float yaw = 0.0f;
        public float pitch = 0.0f;
        public Vec3 entityPos = Vec3.ZERO;
        public final Deque<Vec3> trailPoints = new ArrayDeque<>(14);
        public final ItemStackRenderState itemState = new ItemStackRenderState();
    }
}
