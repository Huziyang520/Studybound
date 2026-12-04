package com.huziyang520.studybound.neoforge.net;

import com.huziyang520.studybound.Constants;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

/** Client asks the server to consume one matching fragment and unlock a geography node. */
public record C2SUnlock(String node) implements CustomPacketPayload {

    public static final Type<C2SUnlock> TYPE =
            new Type<>(Identifier.fromNamespaceAndPath(Constants.MOD_ID, "unlock"));

    public static final StreamCodec<RegistryFriendlyByteBuf, C2SUnlock> CODEC = StreamCodec.of(
            (buf, payload) -> buf.writeUtf(payload.node()),
            buf -> new C2SUnlock(buf.readUtf()));

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
