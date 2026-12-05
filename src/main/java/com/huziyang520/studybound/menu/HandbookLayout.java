package com.huziyang520.studybound.menu;

/**
 * Geometry shared by the handbook menu, the screen and the background texture.
 * Slot coordinates are item top-left positions; the 18x18 well starts one pixel before them.
 */
public final class HandbookLayout {

    public static final int IMAGE_WIDTH = 320;
    public static final int IMAGE_HEIGHT = 260;

    public static final int BOARD_X = 10;
    public static final int BOARD_Y = 24;
    public static final int BOARD_WIDTH = 300;
    public static final int BOARD_HEIGHT = 130;

    /** Slot centres inside the board, in GeographyNodes.ALL order. */
    private static final int[] BOARD_CX = {150, 123, 113, 175, 240, 112, 247, 12, 176, 190};
    private static final int[] BOARD_CY = {65, 60, 81, 94, 79, 22, 32, 55, 118, 74};

    public static final int PLAYER_X = 79;
    public static final int PLAYER_Y = 170;
    public static final int HOTBAR_Y = 228;
    public static final int SLOT_STEP = 18;

    private HandbookLayout() {
    }

    public static int boardSlotX(int index) {
        return BOARD_X + BOARD_CX[index] - 8;
    }

    public static int boardSlotY(int index) {
        return BOARD_Y + BOARD_CY[index] - 8;
    }

    public static int playerSlotX(int column) {
        return PLAYER_X + column * SLOT_STEP + 1;
    }

    public static int playerSlotY(int row) {
        return PLAYER_Y + row * SLOT_STEP + 1;
    }

    public static int hotbarSlotY() {
        return HOTBAR_Y + 1;
    }
}
