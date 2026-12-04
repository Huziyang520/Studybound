package com.huziyang520.studybound.neoforge.client;

import net.minecraft.client.Minecraft;

import java.util.List;

/** Client-only helpers. Only reached from client code paths. */
public final class StudyboundClient {

    private StudyboundClient() {
    }

    public static void openSystem(List<String> unlocked) {
        Minecraft minecraft = Minecraft.getInstance();
        minecraft.execute(() -> minecraft.setScreenAndShow(new GeographySystemScreen(unlocked)));
    }
}
