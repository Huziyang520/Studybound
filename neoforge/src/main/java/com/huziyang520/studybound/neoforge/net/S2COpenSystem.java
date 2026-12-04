package com.huziyang520.studybound.neoforge.net;

import com.huziyang520.studybound.Constants;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

import java.util.ArrayList;
import java.util.List;

/** Server sends the set of unlocked geography nodes, then the client opens the 3D system page. */
public record S2COpenSystem(List<String> unlocked) implements CustomPacketPayload {

    public static final Type<S2COpenSystem> TYPE =
            new Type<>(Identifier.fromNamespaceAndPath(Constants.MOD_ID, "open_system"));

    public static final StreamCodec<RegistryFriendlyByteBuf, S2COpenSystem> CODEC = StreamCodec.of(
            (buf, payload) -> {
                buf.writeVarInt(payload.unlocked().size());
                for (String node : payload.unlocked()) {
                    buf.writeUtf(node);
                }
            },
            buf -> {
                int size = buf.readVarInt();
                List<String> unlocked = new ArrayList<>();
                for (int i = 0; i < size; i++) {
                    unlocked.add(buf.readUtf());
                }
                return new S2COpenSystem(unlocked);
            });

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
