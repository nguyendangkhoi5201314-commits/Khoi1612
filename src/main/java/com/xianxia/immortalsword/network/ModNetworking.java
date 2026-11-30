package com.xianxia.immortalsword.network;

import com.xianxia.immortalsword.cultivation.CultivationData;
import com.xianxia.immortalsword.cultivation.CultivationManager;
import com.xianxia.immortalsword.cultivation.SkillType;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.PlayerLookup;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.level.ServerPlayer;

public class ModNetworking {

    public static void registerPayloads() {
        PayloadTypeRegistry.playC2S().register(SwordActionC2SPayload.TYPE, SwordActionC2SPayload.STREAM_CODEC);
        PayloadTypeRegistry.playS2C().register(CultivationSyncS2CPayload.TYPE, CultivationSyncS2CPayload.STREAM_CODEC);
    }

    public static void registerServerReceivers() {
        ServerPlayNetworking.registerGlobalReceiver(SwordActionC2SPayload.TYPE, (payload, context) -> {
            ServerPlayer player = context.player();
            context.server().execute(() -> {
                switch (payload.action()) {
                    case TOGGLE_SUMMON -> CultivationManager.handleToggleSummon(player);
                    case TOGGLE_RIDING -> CultivationManager.handleToggleRiding(player);
                    case CYCLE_FORMATION -> CultivationManager.handleCycleFormation(player);
                    case CYCLE_COUNT -> CultivationManager.handleCycleCount(player);
                    case CAST_SKILL -> CultivationManager.handleCastSkill(player, SkillType.byOrdinal(payload.parameter()));
                    case SYNC_FLIGHT_ORIENTATION -> {
                        CultivationData data = CultivationManager.getServerData(player.getUUID());
                        data.setFlightRoll(payload.flightRoll());
                        data.setFlightPitch(payload.flightPitch());
                    }
                }
            });
        });
    }

    public static void syncToTrackingAndSelf(ServerPlayer player, CultivationData data) {
        CultivationSyncS2CPayload packet = CultivationSyncS2CPayload.fromData(player.getUUID(), data);
        ServerPlayNetworking.send(player, packet);
        for (ServerPlayer watcher : PlayerLookup.tracking(player)) {
            if (watcher != player) {
                ServerPlayNetworking.send(watcher, packet);
            }
        }
    }
}
