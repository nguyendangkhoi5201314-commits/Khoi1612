package com.xianxia.immortalsword.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.xianxia.immortalsword.ImmortalSwordMod;
import com.xianxia.immortalsword.cultivation.SkillType;
import com.xianxia.immortalsword.cultivation.SwordType;
import com.xianxia.immortalsword.entity.SwordProjectileEntity;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import org.joml.Matrix4f;

public class SwordProjectileEntityRenderer extends EntityRenderer<SwordProjectileEntity, SwordProjectileEntityRenderer.ProjectileState> {
    private static final ResourceLocation RIFT_TEX =
        ImmortalSwordMod.id("textures/entity/spatial_rift.png");

    public SwordProjectileEntityRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public ProjectileState createRenderState() {
        return new ProjectileState();
    }

    @Override
    public void extractRenderState(SwordProjectileEntity entity, ProjectileState state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.skillType = entity.getSkillType();
        state.swordType = entity.getSwordType();
        state.yaw = entity.getYRot();
        state.pitch = entity.getXRot();
        state.roll = entity.getRollDegrees();
        state.lifeTicks = entity.getLifeTicks() + partialTick;
    }

    @Override
    public void render(ProjectileState state, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight) {
        poseStack.pushPose();
        poseStack.translate(0.0, 0.35, 0.0);
        poseStack.mulPose(Axis.YP.rotationDegrees(-state.yaw));
        poseStack.mulPose(Axis.XP.rotationDegrees(state.pitch));
        poseStack.mulPose(Axis.ZP.rotationDegrees(state.roll));

        SwordType sword = state.swordType;

        if (state.skillType == SkillType.SPATIAL_RIFT) {
            renderSpatialRift(poseStack, bufferSource, sword, state.lifeTicks);
        } else if (state.skillType == SkillType.SWORD_SLASH) {
            renderCrescentSlash(poseStack, bufferSource, sword);
        } else {
            renderSwordQiWave(poseStack, bufferSource, sword);
        }

        poseStack.popPose();
        super.render(state, poseStack, bufferSource, packedLight);
    }

    private void renderSwordQiWave(PoseStack poseStack, MultiBufferSource bufferSource, SwordType sword) {
        VertexConsumer consumer = bufferSource.getBuffer(RenderType.debugQuads());
        Matrix4f mat = poseStack.last().pose();

        float r1 = sword.primaryRed(), g1 = sword.primaryGreen(), b1 = sword.primaryBlue();
        float r2 = sword.secondaryRed(), g2 = sword.secondaryGreen(), b2 = sword.secondaryBlue();

        // Piercing diamond energy lance
        consumer.addVertex(mat, 0.0f, 0.0f, 1.4f).setColor(1.0f, 1.0f, 1.0f, 0.95f);
        consumer.addVertex(mat, -0.45f, 0.0f, 0.0f).setColor(r1, g1, b1, 0.8f);
        consumer.addVertex(mat, 0.0f, 0.0f, -1.6f).setColor(r2, g2, b2, 0.15f);
        consumer.addVertex(mat, 0.45f, 0.0f, 0.0f).setColor(r1, g1, b1, 0.8f);
    }

    private void renderCrescentSlash(PoseStack poseStack, MultiBufferSource bufferSource, SwordType sword) {
        VertexConsumer consumer = bufferSource.getBuffer(RenderType.debugQuads());
        Matrix4f mat = poseStack.last().pose();

        float r1 = sword.primaryRed(), g1 = sword.primaryGreen(), b1 = sword.primaryBlue();
        float r2 = sword.secondaryRed(), g2 = sword.secondaryGreen(), b2 = sword.secondaryBlue();

        int segments = 10;
        float radius = 2.2f;
        for (int i = 0; i < segments; i++) {
            float a0 = Mth.lerp((float) i / segments, -1.15f, 1.15f);
            float a1 = Mth.lerp((float) (i + 1) / segments, -1.15f, 1.15f);

            float x0Outer = Mth.sin(a0) * radius;
            float z0Outer = Mth.cos(a0) * radius - 1.2f;
            float x1Outer = Mth.sin(a1) * radius;
            float z1Outer = Mth.cos(a1) * radius - 1.2f;

            float x0Inner = Mth.sin(a0) * (radius * 0.65f);
            float z0Inner = Mth.cos(a0) * (radius * 0.65f) - 1.35f;
            float x1Inner = Mth.sin(a1) * (radius * 0.65f);
            float z1Inner = Mth.cos(a1) * (radius * 0.65f) - 1.35f;

            consumer.addVertex(mat, x0Inner, 0.0f, z0Inner).setColor(r2, g2, b2, 0.25f);
            consumer.addVertex(mat, x0Outer, 0.0f, z0Outer).setColor(r1, g1, b1, 0.92f);
            consumer.addVertex(mat, x1Outer, 0.0f, z1Outer).setColor(r1, g1, b1, 0.92f);
            consumer.addVertex(mat, x1Inner, 0.0f, z1Inner).setColor(r2, g2, b2, 0.25f);
        }
    }

    private void renderSpatialRift(PoseStack poseStack, MultiBufferSource bufferSource, SwordType sword, float life) {
        float pulse = 1.0f + Mth.sin(life * 0.35f) * 0.12f;
        float w = 2.4f * pulse;
        float h = 1.6f * pulse;

        VertexConsumer consumer = bufferSource.getBuffer(RenderType.entityTranslucentEmissive(RIFT_TEX));
        Matrix4f mat = poseStack.last().pose();

        float r = sword.primaryRed(), g = sword.primaryGreen(), b = sword.primaryBlue();
        consumer.addVertex(mat, -w, -h, 0.0f).setColor(r, g, b, 0.95f).setUv(0.0f, 1.0f)
            .setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(0.0f, 0.0f, 1.0f);
        consumer.addVertex(mat, w, -h, 0.0f).setColor(r, g, b, 0.95f).setUv(1.0f, 1.0f)
            .setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(0.0f, 0.0f, 1.0f);
        consumer.addVertex(mat, w, h, 0.0f).setColor(r, g, b, 0.95f).setUv(1.0f, 0.0f)
            .setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(0.0f, 0.0f, 1.0f);
        consumer.addVertex(mat, -w, h, 0.0f).setColor(r, g, b, 0.95f).setUv(0.0f, 0.0f)
            .setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(0.0f, 0.0f, 1.0f);
    }

    public static class ProjectileState extends EntityRenderState {
        public SkillType skillType = SkillType.SWORD_QI;
        public SwordType swordType = SwordType.ANCIENT_IMMORTAL;
        public float yaw = 0.0f;
        public float pitch = 0.0f;
        public float roll = 0.0f;
        public float lifeTicks = 0.0f;
    }
}
