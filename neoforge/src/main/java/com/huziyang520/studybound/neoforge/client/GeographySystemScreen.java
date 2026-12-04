package com.huziyang520.studybound.neoforge.client;

import com.sighs.apricityui.init.Document;
import com.sighs.apricityui.init.Element;
import com.sighs.apricityui.screen.ApricityScreen;

import java.util.List;

/** The interactive 3D Solar System page. Java injects the unlocked set; the page script renders it. */
public class GeographySystemScreen extends ApricityScreen {

    private final List<String> unlocked;

    public GeographySystemScreen(List<String> unlocked) {
        super("screens/studybound/geography_system.html");
        this.unlocked = unlocked;
    }

    @Override
    protected void init() {
        super.init();
        pushData();
    }

    private void pushData() {
        Document document = getLinkedDocument();
        if (document == null) {
            return;
        }
        Element payload = document.getElementById("payload");
        if (payload != null) {
            payload.setAttribute("data-unlocked", String.join(",", unlocked));
        }
    }
}
