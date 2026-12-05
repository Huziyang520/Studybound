package com.huziyang520.studybound.item;

import com.huziyang520.studybound.geography.GeographyBoardData;
import com.huziyang520.studybound.menu.HandbookMenu;
import com.huziyang520.studybound.net.S2COpenSystem;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.items.ItemStackHandler;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.List;
import java.util.function.Consumer;

/**
 * Right-click opens the chest-style geography board; sneak + right-click sends the unlocked set
 * to the client to open the interactive 3D Solar System page.
 */
public class GeographyHandbookItem extends Item {

    private static final Component TITLE = Component.translatable("gui.studybound.handbook.title");

    public GeographyHandbookItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (player instanceof ServerPlayer serverPlayer) {
            if (player.isShiftKeyDown()) {
                List<String> unlocked = GeographyBoardData.unlocked(serverPlayer);
                PacketDistributor.sendToPlayer(serverPlayer, new S2COpenSystem(unlocked));
            } else {
                ItemStackHandler handler = GeographyBoardData.handler(serverPlayer);
                serverPlayer.openMenu(new SimpleMenuProvider(
                        (containerId, inventory, p) -> new HandbookMenu(containerId, inventory, handler),
                        TITLE));
            }
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display,
                                Consumer<Component> tooltip, TooltipFlag flag) {
        tooltip.accept(Component.translatable("tooltip.studybound.geography_handbook.use").withStyle(ChatFormatting.GRAY));
        tooltip.accept(Component.translatable("tooltip.studybound.geography_handbook.view").withStyle(ChatFormatting.DARK_GRAY));
    }
}
