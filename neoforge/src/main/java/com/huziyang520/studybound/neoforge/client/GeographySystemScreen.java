package com.huziyang520.studybound.neoforge.client;

import com.huziyang520.studybound.neoforge.progress.GeographyProgress;
import com.sighs.apricityui.init.Document;
import com.sighs.apricityui.init.Element;
import com.sighs.apricityui.screen.ApricityScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;

import java.util.Set;

/** The interactive 3D Solar System page. Java injects the unlocked set; the page script renders it. */
public class GeographySystemScreen extends ApricityScreen {

    public GeographySystemScreen() {
        super("screens/studybound/geography_system.html");
    }

    @Override
    protected void init() {
        super.init();
        StudyboundClient.currentSystem = this;
        pushData();
    }

    @Override
    public void removed() {
        if (StudyboundClient.currentSystem == this) {
            StudyboundClient.currentSystem = null;
        }
        super.removed();
    }

    private void pushData() {
        Document document = getLinkedDocument();
        if (document == null) {
            return;
        }
        Player player = Minecraft.getInstance().player;
        if (player == null) {
            return;
        }
        Set<String> unlocked = GeographyProgress.get(player);
        Element payload = document.getElementById("payload");
        if (payload != null) {
            payload.setAttribute("data-unlocked", String.join(",", unlocked));
        }
    }
}
