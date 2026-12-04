package com.huziyang520.studybound.neoforge.net;

import com.huziyang520.studybound.GeographyNodes;
import com.huziyang520.studybound.neoforge.StudyboundRegistry;
import com.huziyang520.studybound.neoforge.progress.GeographyProgress;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/** Server-side unlock: validate the node, consume one matching fragment, persist progress. */
public final class GeographyUnlockService {

    private GeographyUnlockService() {
    }

    public static boolean tryUnlock(ServerPlayer player, String node) {
        if (node == null || !GeographyNodes.contains(node)) {
            return false;
        }
        if (GeographyProgress.isUnlocked(player, node)) {
            return true;
        }
        Item fragment = StudyboundRegistry.fragmentItem(node);
        if (fragment == null) {
            return false;
        }
        Inventory inventory = player.getInventory();
        for (int i = 0; i < inventory.getContainerSize(); i++) {
            ItemStack stack = inventory.getItem(i);
            if (!stack.isEmpty() && stack.is(fragment)) {
                stack.shrink(1);
                GeographyProgress.unlock(player, node);
                return true;
            }
        }
        return false;
    }
}
