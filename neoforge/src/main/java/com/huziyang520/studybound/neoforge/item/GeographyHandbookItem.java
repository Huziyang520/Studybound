package com.huziyang520.studybound.neoforge.item;

import com.huziyang520.studybound.neoforge.client.StudyboundClient;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;

/**
 * Opens the geography collection board. The screen is client-only; on the logical server this
 * branch is never taken, so no client class is loaded there.
 */
public class GeographyHandbookItem extends Item {

    public GeographyHandbookItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (level.isClientSide()) {
            StudyboundClient.openBoard();
        }
        return InteractionResult.SUCCESS;
    }
}
