package com.huziyang520.studybound.neoforge.geography;

import com.huziyang520.studybound.GeographyNodes;
import com.huziyang520.studybound.neoforge.StudyboundRegistry;
import com.sighs.apricityui.config.ApricitySavedData;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.ItemStackHandler;

import java.util.ArrayList;
import java.util.List;

/**
 * Bridges the AUI container board storage with Java: the board is a per-player SavedData inventory
 * (container id {@code saved_data}, one slot per celestial body). A node is unlocked when its slot
 * holds the matching fragment.
 */
public final class GeographyBoardData {

    public static final String INVENTORY_KEY = "saved_data";

    private GeographyBoardData() {
    }

    public static String dataName(ServerPlayer player) {
        return "studybound_geography_" + player.getUUID().toString().replace("-", "");
    }

    public static ItemStackHandler handler(ServerPlayer player) {
        MinecraftServer server = player.level().getServer();
        ApricitySavedData data = ApricitySavedData.get(server, dataName(player));
        return data.getOrCreate(INVENTORY_KEY, GeographyNodes.ALL.size());
    }

    public static List<String> unlocked(ServerPlayer player) {
        ItemStackHandler handler = handler(player);
        List<String> result = new ArrayList<>();
        List<GeographyNodes.Node> nodes = GeographyNodes.ALL;
        for (int i = 0; i < nodes.size(); i++) {
            String node = nodes.get(i).id();
            Item fragment = StudyboundRegistry.fragmentItem(node);
            if (fragment == null) {
                continue;
            }
            ItemStack stack = handler.getStackInSlot(i);
            if (!stack.isEmpty() && stack.is(fragment)) {
                result.add(node);
            }
        }
        return result;
    }
}
