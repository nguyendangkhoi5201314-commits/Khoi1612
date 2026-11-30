package com.xianxia.immortalsword.client;

import com.xianxia.immortalsword.ImmortalSwordMod;
import com.xianxia.immortalsword.client.gui.CultivationHudOverlay;
import com.xianxia.immortalsword.client.input.ModKeybindings;
import com.xianxia.immortalsword.client.particle.SpiritualParticleSpawner;
import com.xianxia.immortalsword.client.render.CultivationRenderFeature;
import com.xianxia.immortalsword.client.render.FlyingSwordEntityRenderer;
import com.xianxia.immortalsword.client.render.SwordProjectileEntityRenderer;
import com.xianxia.immortalsword.cultivation.CultivationData;
import com.xianxia.immortalsword.cultivation.CultivationManager;
import com.xianxia.immortalsword.entity.ModEntities;
import com.xianxia.immortalsword.network.CultivationSyncS2CPayload;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.LivingEntityFeatureRendererRegistrationCallback;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.world.entity.EntityType;

public class ImmortalSwordClientMod implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        ModKeybindings.register();

        EntityRendererRegistry.register(ModEntities.FLYING_SWORD, FlyingSwordEntityRenderer::new);
        EntityRendererRegistry.register(ModEntities.SWORD_PROJECTILE, SwordProjectileEntityRenderer::new);

        LivingEntityFeatureRendererRegistrationCallback.EVENT.register((entityType, entityRenderer, registrationHelper, context) -> {
            if (entityType == EntityType.PLAYER && entityRenderer.getModel() instanceof PlayerModel) {
                @SuppressWarnings("unchecked")
                RenderLayerParent<AvatarRenderState, PlayerModel> parent =
                    (RenderLayerParent<AvatarRenderState, PlayerModel>) entityRenderer;
                registrationHelper.register(new CultivationRenderFeature(parent, context.getItemModelResolver()));
            }
        });

        HudElementRegistry.addLast(ImmortalSwordMod.id("cultivation_hud"), CultivationHudOverlay::render);

        ClientPlayNetworking.registerGlobalReceiver(CultivationSyncS2CPayload.TYPE, (payload, context) -> {
            context.client().execute(() -> {
                var mc = context.client();
                boolean isLocal = mc.player != null && mc.player.getUUID().equals(payload.playerUuid());
                CultivationData data = CultivationManager.getClientData(payload.playerUuid(), isLocal);
                payload.applyTo(data);
            });
        });

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            ModKeybindings.tick(client);
            if (client.level != null && client.player != null && !client.isPaused()) {
                CultivationData localData = CultivationManager.getClientData(client.player.getUUID(), true);
                localData.tickTimers();
                SpiritualParticleSpawner.tickClientEffects(client);
            }
        });
    }
}
