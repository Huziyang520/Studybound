package com.huziyang520.studybound.neoforge.client;

import com.huziyang520.studybound.GeographyNodes;
import com.huziyang520.studybound.neoforge.progress.GeographyProgress;
import com.sighs.apricityui.init.Document;
import com.sighs.apricityui.init.Element;
import com.sighs.apricityui.screen.ApricityScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;

import java.util.Set;

/** The Solar System page. Shows and animates only the celestial bodies the player has unlocked. */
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

        Element sun = document.getElementById("sun");
        if (sun != null) {
            sun.setAttribute("class", unlocked.contains("sun") ? "sun" : "sun locked");
        }

        for (GeographyNodes.Node node : GeographyNodes.ALL) {
            boolean on = unlocked.contains(node.id());
            Element orbit = document.getElementById("orbit-" + node.id());
            if (orbit != null) {
                orbit.setAttribute("class", on ? "orbit" : "orbit locked");
            }
            Element legend = document.getElementById("legend-" + node.id());
            if (legend != null) {
                legend.setAttribute("class", on ? "legend-item" : "legend-item locked");
            }
        }
    }
}
