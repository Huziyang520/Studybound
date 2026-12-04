package com.huziyang520.studybound.neoforge.net;

import com.huziyang520.studybound.Constants;
import com.huziyang520.studybound.neoforge.client.StudyboundClient;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

/** Registers the studybound payloads (server only tells the client to open the 3D system). */
public final class StudyboundNetwork {

    private StudyboundNetwork() {
    }

    public static void register(IEventBus eventBus) {
        eventBus.addListener(RegisterPayloadHandlersEvent.class, StudyboundNetwork::onRegisterPayloads);
    }

    private static void onRegisterPayloads(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar(Constants.MOD_ID).versioned("1").optional();
        registrar.playToClient(S2COpenSystem.TYPE, S2COpenSystem.CODEC, StudyboundNetwork::handleOpenSystem);
    }

    private static void handleOpenSystem(S2COpenSystem payload, IPayloadContext context) {
        context.enqueueWork(() -> StudyboundClient.openSystem(payload.unlocked()));
    }
}
