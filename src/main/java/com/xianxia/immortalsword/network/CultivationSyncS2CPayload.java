package com.xianxia.immortalsword.network;

import com.xianxia.immortalsword.ImmortalSwordMod;
import com.xianxia.immortalsword.cultivation.CultivationData;
import com.xianxia.immortalsword.cultivation.SwordFormation;
import com.xianxia.immortalsword.cultivation.SwordType;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

import java.util.UUID;

public record CultivationSyncS2CPayload(
    UUID playerUuid,
    int swordTypeOrdinal,
    int formationOrdinal,
    int swordCount,
    boolean swordsSummoned,
    boolean swordRiding,
    boolean shieldActive,
    boolean domainActive,
    float spiritualQi,
    float maxSpiritualQi,
    float flightRoll,
    float flightPitch
) implements CustomPacketPayload {

    public static final Type<CultivationSyncS2CPayload> TYPE =
        new Type<>(ImmortalSwordMod.id("cultivation_sync_s2c"));

    public static final StreamCodec<FriendlyByteBuf, CultivationSyncS2CPayload> STREAM_CODEC =
        StreamCodec.of(
            (buf, p) -> {
                buf.writeUUID(p.playerUuid);
                buf.writeVarInt(p.swordTypeOrdinal);
                buf.writeVarInt(p.formationOrdinal);
                buf.writeVarInt(p.swordCount);
                buf.writeBoolean(p.swordsSummoned);
                buf.writeBoolean(p.swordRiding);
                buf.writeBoolean(p.shieldActive);
                buf.writeBoolean(p.domainActive);
                buf.writeFloat(p.spiritualQi);
                buf.writeFloat(p.maxSpiritualQi);
                buf.writeFloat(p.flightRoll);
                buf.writeFloat(p.flightPitch);
            },
            buf -> new CultivationSyncS2CPayload(
                buf.readUUID(),
                buf.readVarInt(),
                buf.readVarInt(),
                buf.readVarInt(),
                buf.readBoolean(),
                buf.readBoolean(),
                buf.readBoolean(),
                buf.readBoolean(),
                buf.readFloat(),
                buf.readFloat(),
                buf.readFloat(),
                buf.readFloat()
            )
        );

    public static CultivationSyncS2CPayload fromData(UUID uuid, CultivationData data) {
        return new CultivationSyncS2CPayload(
            uuid,
            data.getActiveSword().ordinal(),
            data.getFormation().ordinal(),
            data.getSwordCount(),
            data.areSwordsSummoned(),
            data.isSwordRiding(),
            data.isSwordShieldActive(),
            data.isSwordDomainActive(),
            data.getSpiritualQi(),
            data.getMaxSpiritualQi(),
            data.getFlightRoll(),
            data.getFlightPitch()
        );
    }

    public void applyTo(CultivationData target) {
        target.setActiveSword(SwordType.byOrdinal(swordTypeOrdinal));
        target.setFormation(SwordFormation.byOrdinal(formationOrdinal));
        target.setSwordCount(swordCount);
        target.setSwordsSummoned(swordsSummoned);
        target.setSwordRiding(swordRiding);
        target.setSwordShieldTicks(shieldActive ? 20 : 0);
        target.setSwordDomainTicks(domainActive ? 20 : 0);
        target.setMaxSpiritualQi(maxSpiritualQi);
        target.setSpiritualQi(spiritualQi);
        target.setFlightRoll(flightRoll);
        target.setFlightPitch(flightPitch);
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
