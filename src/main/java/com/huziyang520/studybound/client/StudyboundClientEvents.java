package com.huziyang520.studybound.client;

import com.huziyang520.studybound.Constants;
import com.huziyang520.studybound.menu.StudyboundMenus;
import net.minecraft.resources.Identifier;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.client.event.RegisterSpecialModelRendererEvent;

/** Client-only registration that must not be loaded on a dedicated server. */
@EventBusSubscriber(modid = Constants.MOD_ID, value = Dist.CLIENT)
public final class StudyboundClientEvents {

    private StudyboundClientEvents() {
    }

    @SubscribeEvent
    public static void registerScreens(RegisterMenuScreensEvent event) {
        event.register(StudyboundMenus.HANDBOOK.get(), HandbookScreen::new);
    }

    @SubscribeEvent
    public static void registerSpecialRenderers(RegisterSpecialModelRendererEvent event) {
        event.register(Identifier.fromNamespaceAndPath(Constants.MOD_ID, "planet"),
                PlanetSpecialRenderer.Unbaked.CODEC);
    }
}
