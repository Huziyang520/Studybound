package com.huziyang520.studybound.client;

import com.sighs.apricityui.event.Event;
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

    /**
     * Screens replaced via setScreen do not receive onClose, so dispatch the page unload here.
     * The page stops its animation loop on unload; without this a replaced screen keeps a loop
     * running against a disposed document.
     */
    @Override
    public void removed() {
        Document document = getLinkedDocument();
        if (document != null && document.body != null) {
            Event.triggerSingle(new Event(document.body, "unload", false));
        }
        super.removed();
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
