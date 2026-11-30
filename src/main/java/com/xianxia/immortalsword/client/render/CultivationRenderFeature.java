package com.xianxia.immortalsword.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.xianxia.immortalsword.ImmortalSwordMod;
import com.xianxia.immortalsword.config.ModConfig;
import com.xianxia.immortalsword.cultivation.CultivationData;
import com.xianxia.immortalsword.cultivation.CultivationManager;
import com.xianxia.immortalsword.cultivation.SwordFormation;
import com.xianxia.immortalsword.cultivation.SwordType;
import com.xianxia.immortalsword.item.ModItems;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.PlayerRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.joml.Matrix4f;

public class CultivationRenderFeature extends RenderLayer<PlayerRenderState, PlayerModel> {
    private static final ResourceLocation DOMAIN_CIRCLE_TEX =
        ImmortalSwordMod.id("textures/entity/sword_domain_circle.png");

    private final ItemRenderer itemRenderer;

    public CultivationRenderFeature(RenderLayerParent<PlayerRenderState, PlayerModel> renderer, ItemRenderer itemRenderer) {
        super(renderer);
        this.itemRenderer = itemRenderer;
    }

    @Override
    public void render(
        PoseStack poseStack,
        MultiBufferSource bufferSource,
        int packedLight,
        PlayerRenderState state,
        float netHeadYaw,
        float headPitch
    ) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) return;

        Player player = mc.level.getPlayerByUUID(state.uuid);
        if (player == null || player.isInvisible()) return;

        CultivationData data = CultivationManager.getClientData(player.getUUID(), player == mc.player);
        ModConfig cfg = ModConfig.get();

        SwordType sword = data.getActiveSword();
        ItemStack swordStack = new ItemStack(ModItems.SWORD_ITEMS.get(sword));
        float time = state.ageInTicks;

        // 1. Render Riding Sword beneath the player's feet
        if (data.isSwordRiding()) {
            renderRidingSword(poseStack, bufferSource, swordStack, data, time);
        }

        // 2. Render Orbiting Floating Swords (1, 2, 4, 6, or 8 swords)
        if (data.areSwordsSummoned() && cfg.enableSwordOrbit) {
            renderOrbitingSwords(poseStack, bufferSource, swordStack, data, cfg, time);
        }

        // 3. Render Sword Shield rotating protective blades & rune ring
        if (data.isSwordShieldActive()) {
            renderSwordShield(poseStack, bufferSource, swordStack, sword, time);
        }

        // 4. Render Sword Domain spiritual magic circle
        if (data.isSwordDomainActive()) {
            renderSwordDomain(poseStack, bufferSource, sword, time);
        }
    }

    private void renderRidingSword(
        PoseStack poseStack,
        MultiBufferSource bufferSource,
        ItemStack swordStack,
        CultivationData data,
        float time
    ) {
        poseStack.pushPose();
        // Position beneath player boots
        float hoverBob = Mth.sin(time * 0.18f) * 0.03f;
        poseStack.translate(0.0, 1.48 + hoverBob, 0.0);

        // Bank and pitch smoothly with player's sword flight trajectory
        poseStack.mulPose(Axis.ZP.rotationDegrees(data.getFlightRoll()));
        poseStack.mulPose(Axis.XP.rotationDegrees(data.getFlightPitch()));

        // Lay the Chinese Jian sword flat horizontally pointing forward
        poseStack.mulPose(Axis.XP.rotationDegrees(90.0f));
        poseStack.mulPose(Axis.ZP.rotationDegrees(-45.0f));
        poseStack.scale(1.65f, 1.65f, 1.65f);

        this.itemRenderer.renderStatic(
            swordStack,
            ItemDisplayContext.FIXED,
            LightTexture.FULL_BRIGHT,
            OverlayTexture.NO_OVERLAY,
            poseStack,
            bufferSource,
            null,
            0
        );
        poseStack.popPose();
    }

    private void renderOrbitingSwords(
        PoseStack poseStack,
        MultiBufferSource bufferSource,
        ItemStack swordStack,
        CultivationData data,
        ModConfig cfg,
        float time
    ) {
        int count = Math.min(data.getSwordCount(), cfg.maxFloatingSwords);
        // Reserve 1 sword underneath feet if riding and count > 1
        int orbitCount = (data.isSwordRiding() && count > 1) ? count - 1 : count;

        float summonProgress = data.getSummonAnimationTicks() > 0
            ? 1.0f - (data.getSummonAnimationTicks() / 20.0f)
            : 1.0f;
        float scale = Mth.lerp(summonProgress, 0.05f, 0.95f);
        float speed = cfg.orbitRotationSpeed * 0.06f;
        float radius = cfg.orbitRadius * 0.72f;
        SwordFormation formation = data.getFormation();

        for (int i = 0; i < orbitCount; i++) {
            poseStack.pushPose();

            float fraction = (float) i / (float) Math.max(1, orbitCount);
            float baseAngle = (fraction * Mth.TWO_PI) + (time * speed);
            float floatWave = Mth.sin(time * 0.14f + i * 1.1f) * 0.08f;

            switch (formation) {
                case LOTUS_HALO -> {
                    // Floating vertical halo behind the cultivator's back
                    float haloRadius = 0.78f + (orbitCount * 0.04f);
                    float ox = Mth.cos(baseAngle) * haloRadius;
                    float oy = 0.42f + Mth.sin(baseAngle) * haloRadius + floatWave;
                    float oz = 0.48f;
                    poseStack.translate(ox, oy, oz);
                    poseStack.mulPose(Axis.ZP.rotation((baseAngle) + Mth.HALF_PI));
                    poseStack.mulPose(Axis.XP.rotationDegrees(15.0f));
                }
                case BIG_DIPPER -> {
                    // Constellation arc behind shoulders
                    float spread = (i - (orbitCount - 1) * 0.5f) * 0.34f;
                    float arcY = 0.35f + Math.abs(spread) * 0.35f + floatWave;
                    float arcZ = 0.45f + Math.abs(spread) * 0.18f;
                    poseStack.translate(spread, arcY, arcZ);
                    poseStack.mulPose(Axis.ZP.rotationDegrees(spread * 28.0f));
                    poseStack.mulPose(Axis.XP.rotationDegrees(12.0f));
                }
                case SWORD_WINGS -> {
                    // Symmetrical feathered sword wings on left and right back
                    boolean rightWing = (i % 2 == 0);
                    int wingTier = i / 2;
                    float sign = rightWing ? -1.0f : 1.0f;
                    float wingX = sign * (0.45f + wingTier * 0.28f);
                    float wingY = 0.32f + wingTier * 0.16f + floatWave;
                    float wingZ = 0.42f + wingTier * 0.12f;
                    poseStack.translate(wingX, wingY, wingZ);
                    poseStack.mulPose(Axis.ZP.rotationDegrees(sign * (35.0f + wingTier * 14.0f)));
                    poseStack.mulPose(Axis.YP.rotationDegrees(sign * 18.0f));
                }
                case GUARDIAN_SPHERE -> {
                    // 360-degree protective ring orbiting around waist/chest
                    float ox = Mth.cos(baseAngle) * radius;
                    float oz = Mth.sin(baseAngle) * radius;
                    poseStack.translate(ox, 0.55f + floatWave, oz);
                    poseStack.mulPose(Axis.YP.rotation(-baseAngle));
                    poseStack.mulPose(Axis.XP.rotationDegrees(22.0f));
                }
                case HEAVENLY_ARRAY -> {
                    // Counter-rotating Taiji wheel behind back
                    float dir = (i % 2 == 0) ? 1.0f : -1.0f;
                    float wheelAngle = (fraction * Mth.TWO_PI) + (time * speed * dir);
                    float r = (i % 2 == 0) ? 0.92f : 0.58f;
                    poseStack.translate(Mth.cos(wheelAngle) * r, 0.45f + Mth.sin(wheelAngle) * r, 0.52f);
                    poseStack.mulPose(Axis.ZP.rotation(wheelAngle + Mth.HALF_PI));
                }
            }

            // Orient sword blade tip upward (+45 deg compensates diagonal item sprite)
            poseStack.mulPose(Axis.ZP.rotationDegrees(-45.0f));
            poseStack.scale(scale, scale, scale);

            this.itemRenderer.renderStatic(
                swordStack,
                ItemDisplayContext.FIXED,
                LightTexture.FULL_BRIGHT,
                OverlayTexture.NO_OVERLAY,
                poseStack,
                bufferSource,
                null,
                i
            );
            poseStack.popPose();
        }
    }

    private void renderSwordShield(
        PoseStack poseStack,
        MultiBufferSource bufferSource,
        ItemStack swordStack,
        SwordType sword,
        float time
    ) {
        int shieldBlades = 6;
        for (int i = 0; i < shieldBlades; i++) {
            poseStack.pushPose();
            float angle = ((float) i / shieldBlades) * Mth.TWO_PI + (time * 0.22f);
            float r = 1.35f;
            poseStack.translate(Mth.cos(angle) * r, 0.65f + Mth.sin(time * 0.25f + i) * 0.1f, Mth.sin(angle) * r);
            poseStack.mulPose(Axis.YP.rotation(-angle + Mth.HALF_PI));
            poseStack.mulPose(Axis.ZP.rotationDegrees(-45.0f));
            poseStack.scale(0.85f, 0.85f, 0.85f);

            this.itemRenderer.renderStatic(
                swordStack,
                ItemDisplayContext.FIXED,
                LightTexture.FULL_BRIGHT,
                OverlayTexture.NO_OVERLAY,
                poseStack,
                bufferSource,
                null,
                100 + i
            );
            poseStack.popPose();
        }
    }

    private void renderSwordDomain(
        PoseStack poseStack,
        MultiBufferSource bufferSource,
        SwordType sword,
        float time
    ) {
        poseStack.pushPose();
        // Ground-level spiritual magic circle beneath the cultivator
        poseStack.translate(0.0, 1.46, 0.0);
        poseStack.mulPose(Axis.YP.rotationDegrees(time * 1.4f));

        float radius = 6.5f;
        VertexConsumer consumer = bufferSource.getBuffer(RenderType.entityTranslucentEmissive(DOMAIN_CIRCLE_TEX));
        Matrix4f mat = poseStack.last().pose();

        float r = sword.primaryRed();
        float g = sword.primaryGreen();
        float b = sword.primaryBlue();
        float alpha = 0.72f;

        consumer.addVertex(mat, -radius, 0.0f, -radius).setColor(r, g, b, alpha).setUv(0.0f, 0.0f)
            .setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(0.0f, 1.0f, 0.0f);
        consumer.addVertex(mat, -radius, 0.0f, radius).setColor(r, g, b, alpha).setUv(0.0f, 1.0f)
            .setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(0.0f, 1.0f, 0.0f);
        consumer.addVertex(mat, radius, 0.0f, radius).setColor(r, g, b, alpha).setUv(1.0f, 1.0f)
            .setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(0.0f, 1.0f, 0.0f);
        consumer.addVertex(mat, radius, 0.0f, -radius).setColor(r, g, b, alpha).setUv(1.0f, 0.0f)
            .setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(0.0f, 1.0f, 0.0f);

        poseStack.popPose();
    }
}
