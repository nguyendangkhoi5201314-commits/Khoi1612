package com.xianxia.immortalsword.network;

import com.xianxia.immortalsword.ImmortalSwordMod;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public record SwordActionC2SPayload(
    ActionType action,
    int parameter,
    float flightRoll,
    float flightPitch
) implements CustomPacketPayload {

    public enum ActionType {
        TOGGLE_SUMMON,
        TOGGLE_RIDING,
        CYCLE_FORMATION,
        CYCLE_COUNT,
        CAST_SKILL,
        SYNC_FLIGHT_ORIENTATION;

        public static ActionType byOrdinal(int ord) {
            ActionType[] values = values();
            return (ord >= 0 && ord < values.length) ? values[ord] : TOGGLE_SUMMON;
        }
    }

    public static final Type<SwordActionC2SPayload> TYPE =
        new Type<>(ImmortalSwordMod.id("sword_action_c2s"));

    public static final StreamCodec<FriendlyByteBuf, SwordActionC2SPayload> STREAM_CODEC =
        StreamCodec.of(
            (buf, payload) -> {
                buf.writeVarInt(payload.action.ordinal());
                buf.writeVarInt(payload.parameter);
                buf.writeFloat(payload.flightRoll);
                buf.writeFloat(payload.flightPitch);
            },
            buf -> new SwordActionC2SPayload(
                ActionType.byOrdinal(buf.readVarInt()),
                buf.readVarInt(),
                buf.readFloat(),
                buf.readFloat()
            )
        );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
