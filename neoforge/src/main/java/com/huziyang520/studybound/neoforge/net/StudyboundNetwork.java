package com.huziyang520.studybound.neoforge.net;

import com.huziyang520.studybound.Constants;
import com.huziyang520.studybound.neoforge.client.StudyboundClient;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

/** Registers the studybound payloads and routes them on the correct side. */
public final class StudyboundNetwork {

    private StudyboundNetwork() {
    }

    public static void register(IEventBus eventBus) {
        eventBus.addListener(RegisterPayloadHandlersEvent.class, StudyboundNetwork::onRegisterPayloads);
    }

    private static void onRegisterPayloads(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar(Constants.MOD_ID).versioned("1").optional();
        registrar.playToServer(C2SUnlock.TYPE, C2SUnlock.CODEC, StudyboundNetwork::handleUnlock);
        registrar.playToClient(S2CUnlocked.TYPE, S2CUnlocked.CODEC, StudyboundNetwork::handleUnlocked);
    }

    private static void handleUnlock(C2SUnlock payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (!(context.player() instanceof ServerPlayer player)) {
                return;
            }
            boolean ok = GeographyUnlockService.tryUnlock(player, payload.node());
            PacketDistributor.sendToPlayer(player, new S2CUnlocked(payload.node(), ok));
        });
    }

    private static void handleUnlocked(S2CUnlocked payload, IPayloadContext context) {
        context.enqueueWork(() -> StudyboundClient.onUnlocked(payload.node(), payload.ok()));
    }
}
