package com.xianxia.immortalsword.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.xianxia.immortalsword.cultivation.SwordType;
import com.xianxia.immortalsword.entity.FlyingSwordEntity;
import com.xianxia.immortalsword.item.ModItems;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayDeque;
import java.util.Deque;

public class FlyingSwordEntityRenderer extends EntityRenderer<FlyingSwordEntity, FlyingSwordEntityRenderer.FlyingSwordState> {
    private final ItemRenderer itemRenderer;

    public FlyingSwordEntityRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.itemRenderer = context.getItemRenderer();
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
    }

    @Override
    public void render(FlyingSwordState state, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight) {
        // Render glowing energy ribbon trail
        SwordTrailRenderer.renderTrail(
            poseStack, bufferSource, state.trailPoints, state.entityPos, state.swordType, 0.14f
        );

        poseStack.pushPose();
        poseStack.translate(0.0, 0.25, 0.0);
        poseStack.mulPose(Axis.YP.rotationDegrees(-state.yaw));
        poseStack.mulPose(Axis.XP.rotationDegrees(state.pitch + 90.0f));
        poseStack.mulPose(Axis.ZP.rotationDegrees(-45.0f));
        poseStack.scale(1.25f, 1.25f, 1.25f);

        ItemStack stack = new ItemStack(ModItems.SWORD_ITEMS.get(state.swordType));
        this.itemRenderer.renderStatic(
            stack,
            ItemDisplayContext.FIXED,
            LightTexture.FULL_BRIGHT,
            OverlayTexture.NO_OVERLAY,
            poseStack,
            bufferSource,
            null,
            0
        );
        poseStack.popPose();
        super.render(state, poseStack, bufferSource, packedLight);
    }

    public static class FlyingSwordState extends EntityRenderState {
        public SwordType swordType = SwordType.ANCIENT_IMMORTAL;
        public float yaw = 0.0f;
        public float pitch = 0.0f;
        public Vec3 entityPos = Vec3.ZERO;
        public final Deque<Vec3> trailPoints = new ArrayDeque<>(14);
    }
}
