package com.xianxia.immortalsword.client;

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
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.client.rendering.v1.LivingEntityFeatureRendererRegistrationCallback;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;

public class ImmortalSwordClientMod implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        ModKeybindings.register();

        // Register custom entity renderers
        EntityRendererRegistry.register(ModEntities.FLYING_SWORD, FlyingSwordEntityRenderer::new);
        EntityRendererRegistry.register(ModEntities.SWORD_PROJECTILE, SwordProjectileEntityRenderer::new);

        // Attach 3D orbiting swords, sword mount, sword shield & domain renderer to all players (SP + MP)
        LivingEntityFeatureRendererRegistrationCallback.EVENT.register((entityType, entityRenderer, registrationHelper, context) -> {
            if (entityRenderer instanceof PlayerRenderer playerRenderer) {
                registrationHelper.register(new CultivationRenderFeature(playerRenderer, context.getItemRenderer()));
            }
        });

        // Register Cultivation Qi & Skill HUD
        HudRenderCallback.EVENT.register(CultivationHudOverlay::render);

        // Receive server synchronization packets for local and remote players
        ClientPlayNetworking.registerGlobalReceiver(CultivationSyncS2CPayload.TYPE, (payload, context) -> {
            context.client().execute(() -> {
                var mc = context.client();
                boolean isLocal = mc.player != null && mc.player.getUUID().equals(payload.playerUuid());
                CultivationData data = CultivationManager.getClientData(payload.playerUuid(), isLocal);
                payload.applyTo(data);
            });
        });

        // Client tick for keybindings, smooth local timers, and optimized particles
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
