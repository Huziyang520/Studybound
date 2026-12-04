package com.huziyang520.studybound.neoforge.net;

import com.huziyang520.studybound.Constants;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

/** Server tells the client whether an unlock request succeeded, so the board can refresh. */
public record S2CUnlocked(String node, boolean ok) implements CustomPacketPayload {

    public static final Type<S2CUnlocked> TYPE =
            new Type<>(Identifier.fromNamespaceAndPath(Constants.MOD_ID, "unlocked"));

    public static final StreamCodec<RegistryFriendlyByteBuf, S2CUnlocked> CODEC = StreamCodec.of(
            (buf, payload) -> {
                buf.writeUtf(payload.node());
                buf.writeBoolean(payload.ok());
            },
            buf -> new S2CUnlocked(buf.readUtf(), buf.readBoolean()));

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
