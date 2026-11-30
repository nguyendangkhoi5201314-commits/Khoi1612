package com.xianxia.immortalsword;

import com.xianxia.immortalsword.config.ModConfig;
import com.xianxia.immortalsword.cultivation.CultivationManager;
import com.xianxia.immortalsword.entity.ModEntities;
import com.xianxia.immortalsword.item.ModItems;
import com.xianxia.immortalsword.network.ModNetworking;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.resources.ResourceLocation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ImmortalSwordMod implements ModInitializer {
    public static final String MOD_ID = "immortal_sword_art";
    public static final Logger LOGGER = LoggerFactory.getLogger("ImmortalSwordArt");

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
    }

    @Override
    public void onInitialize() {
        LOGGER.info("Awakening Xianxia Cultivation: Immortal Sword Art for Minecraft 26.3...");

        ModConfig.load();
        ModEntities.register();
        ModItems.register();
        ModNetworking.registerPayloads();
        ModNetworking.registerServerReceivers();

        ServerTickEvents.END_SERVER_TICK.register(CultivationManager::onServerTick);

        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) ->
            CultivationManager.onPlayerJoin(handler.getPlayer())
        );

        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) ->
            CultivationManager.onPlayerDisconnect(handler.getPlayer().getUUID())
        );

        LOGGER.info("Immortal Sword Art initialized successfully.");
    }
}
