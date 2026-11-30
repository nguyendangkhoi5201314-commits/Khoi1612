package com.xianxia.immortalsword.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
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
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.joml.Matrix4f;

public class CultivationRenderFeature extends RenderLayer<AvatarRenderState, PlayerModel> {
    private static final Identifier DOMAIN_CIRCLE_TEX =
        ImmortalSwordMod.id("textures/entity/sword_domain_circle.png");

    private final ItemModelResolver itemModelResolver;
    private final ItemStackRenderState reusableItemState = new ItemStackRenderState();

    public CultivationRenderFeature(RenderLayerParent<AvatarRenderState, PlayerModel> renderer, ItemModelResolver itemModelResolver) {
        super(renderer);
        this.itemModelResolver = itemModelResolver;
    }

    @Override
    public void submit(
        PoseStack poseStack,
        SubmitNodeCollector submitNodeCollector,
        int packedLight,
        AvatarRenderState state,
        float netHeadYaw,
        float headPitch
    ) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) return;

        Entity entity = mc.level.getEntity(state.id);
        if (!(entity instanceof Player player) || player.isInvisible()) return;

        CultivationData data = CultivationManager.getClientData(player.getUUID(), player == mc.player);
        ModConfig cfg = ModConfig.get();

        SwordType sword = data.getActiveSword();
        ItemStack swordStack = new ItemStack(ModItems.SWORD_ITEMS.get(sword));
        this.itemModelResolver.updateForTopItem(
            this.reusableItemState, swordStack, ItemDisplayContext.FIXED, mc.level, player, 0
        );
        float time = state.ageInTicks;

        if (data.isSwordRiding()) {
            submitRidingSword(poseStack, submitNodeCollector, data, time);
        }

        if (data.areSwordsSummoned() && cfg.enableSwordOrbit) {
            submitOrbitingSwords(poseStack, submitNodeCollector, data, cfg, time);
        }

        if (data.isSwordShieldActive()) {
            submitSwordShield(poseStack, submitNodeCollector, time);
        }

        if (data.isSwordDomainActive()) {
            submitSwordDomain(poseStack, submitNodeCollector, sword, time);
        }
    }

    private void submitRidingSword(
        PoseStack poseStack,
        SubmitNodeCollector submitNodeCollector,
        CultivationData data,
        float time
    ) {
        poseStack.pushPose();
        float hoverBob = Mth.sin(time * 0.18f) * 0.03f;
        poseStack.translate(0.0, 1.48 + hoverBob, 0.0);

        poseStack.mulPose(Axis.ZP.rotationDegrees(data.getFlightRoll()));
        poseStack.mulPose(Axis.XP.rotationDegrees(data.getFlightPitch()));

        poseStack.mulPose(Axis.XP.rotationDegrees(90.0f));
        poseStack.mulPose(Axis.ZP.rotationDegrees(-45.0f));
        poseStack.scale(1.65f, 1.65f, 1.65f);

        this.reusableItemState.submit(
            poseStack, submitNodeCollector, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, 0
        );
        poseStack.popPose();
    }

    private void submitOrbitingSwords(
        PoseStack poseStack,
        SubmitNodeCollector submitNodeCollector,
        CultivationData data,
        ModConfig cfg,
        float time
    ) {
        int count = Math.min(data.getSwordCount(), cfg.maxFloatingSwords);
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
                    float haloRadius = 0.78f + (orbitCount * 0.04f);
                    float ox = Mth.cos(baseAngle) * haloRadius;
                    float oy = 0.42f + Mth.sin(baseAngle) * haloRadius + floatWave;
                    float oz = 0.48f;
                    poseStack.translate(ox, oy, oz);
                    poseStack.mulPose(Axis.ZP.rotation((baseAngle) + Mth.HALF_PI));
                    poseStack.mulPose(Axis.XP.rotationDegrees(15.0f));
                }
                case BIG_DIPPER -> {
                    float spread = (i - (orbitCount - 1) * 0.5f) * 0.34f;
                    float arcY = 0.35f + Math.abs(spread) * 0.35f + floatWave;
                    float arcZ = 0.45f + Math.abs(spread) * 0.18f;
                    poseStack.translate(spread, arcY, arcZ);
                    poseStack.mulPose(Axis.ZP.rotationDegrees(spread * 28.0f));
                    poseStack.mulPose(Axis.XP.rotationDegrees(12.0f));
                }
                case SWORD_WINGS -> {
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
                    float ox = Mth.cos(baseAngle) * radius;
                    float oz = Mth.sin(baseAngle) * radius;
                    poseStack.translate(ox, 0.55f + floatWave, oz);
                    poseStack.mulPose(Axis.YP.rotation(-baseAngle));
                    poseStack.mulPose(Axis.XP.rotationDegrees(22.0f));
                }
                case HEAVENLY_ARRAY -> {
                    float dir = (i % 2 == 0) ? 1.0f : -1.0f;
                    float wheelAngle = (fraction * Mth.TWO_PI) + (time * speed * dir);
                    float r = (i % 2 == 0) ? 0.92f : 0.58f;
                    poseStack.translate(Mth.cos(wheelAngle) * r, 0.45f + Mth.sin(wheelAngle) * r, 0.52f);
                    poseStack.mulPose(Axis.ZP.rotation(wheelAngle + Mth.HALF_PI));
                }
            }

            poseStack.mulPose(Axis.ZP.rotationDegrees(-45.0f));
            poseStack.scale(scale, scale, scale);

            this.reusableItemState.submit(
                poseStack, submitNodeCollector, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, 0
            );
            poseStack.popPose();
        }
    }

    private void submitSwordShield(
        PoseStack poseStack,
        SubmitNodeCollector submitNodeCollector,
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

            this.reusableItemState.submit(
                poseStack, submitNodeCollector, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, 0
            );
            poseStack.popPose();
        }
    }

    private void submitSwordDomain(
        PoseStack poseStack,
        SubmitNodeCollector submitNodeCollector,
        SwordType sword,
        float time
    ) {
        poseStack.pushPose();
        poseStack.translate(0.0, 1.46, 0.0);
        poseStack.mulPose(Axis.YP.rotationDegrees(time * 1.4f));

        float radius = 6.5f;
        float r = sword.primaryRed();
        float g = sword.primaryGreen();
        float b = sword.primaryBlue();
        float alpha = 0.72f;

        submitNodeCollector.submitCustomGeometry(poseStack, RenderTypes.entityTranslucentEmissive(DOMAIN_CIRCLE_TEX), (pose, consumer) -> {
            Matrix4f mat = pose.pose();
            consumer.addVertex(mat, -radius, 0.0f, -radius).setColor(r, g, b, alpha).setUv(0.0f, 0.0f)
                .setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(pose, 0.0f, 1.0f, 0.0f);
            consumer.addVertex(mat, -radius, 0.0f, radius).setColor(r, g, b, alpha).setUv(0.0f, 1.0f)
                .setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(pose, 0.0f, 1.0f, 0.0f);
            consumer.addVertex(mat, radius, 0.0f, radius).setColor(r, g, b, alpha).setUv(1.0f, 1.0f)
                .setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(pose, 0.0f, 1.0f, 0.0f);
            consumer.addVertex(mat, radius, 0.0f, -radius).setColor(r, g, b, alpha).setUv(1.0f, 0.0f)
                .setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(pose, 0.0f, 1.0f, 0.0f);
        });

        poseStack.popPose();
    }
}
