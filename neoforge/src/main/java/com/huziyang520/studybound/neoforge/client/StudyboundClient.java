package com.huziyang520.studybound.neoforge.client;

import net.minecraft.client.Minecraft;

/** Client-side entry points and cross-screen coordination. Only touched from client code paths. */
public final class StudyboundClient {

    public static GeographyBoardScreen currentBoard;
    public static GeographySystemScreen currentSystem;

    private StudyboundClient() {
    }

    public static void openBoard() {
        Minecraft.getInstance().setScreenAndShow(new GeographyBoardScreen());
    }

    public static void openSystem() {
        Minecraft.getInstance().setScreenAndShow(new GeographySystemScreen());
    }

    public static void onUnlocked(String node, boolean ok) {
        Minecraft minecraft = Minecraft.getInstance();
        minecraft.execute(() -> {
            if (currentBoard == null) {
                return;
            }
            if (ok) {
                currentBoard.refresh();
            } else {
                currentBoard.showHint("需要该天体对应的知识碎片");
            }
        });
    }
}
