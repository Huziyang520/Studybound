package com.huziyang520.studybound.item;

import com.huziyang520.studybound.GeographyNodes;
import com.huziyang520.studybound.StudyboundRegistry;
import com.huziyang520.studybound.geography.GeographyBoardData;
import com.huziyang520.studybound.net.S2COpenSystem;
import com.sighs.apricityui.ApricityUI;
import com.sighs.apricityui.container.filter.FilterUtil;
import com.sighs.apricityui.spi.AuiBindingBuilder;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.List;
import java.util.function.Consumer;

/**
 * Right-click opens the geography board (a real AUI container screen with the player inventory and
 * nine square insert slots). Sneak + right-click sends the unlocked set to the client to open the
 * interactive 3D Solar System page.
 */
public class GeographyHandbookItem extends Item {

    private static final String BOARD_PATH = "screens/studybound/geography_board.html";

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
                String dataName = GeographyBoardData.dataName(serverPlayer);
                ApricityUI.menu(serverPlayer, BOARD_PATH).bind(builder -> {
                    AuiBindingBuilder.SlotBindingStep step =
                            builder.saveddata(dataName, GeographyNodes.ALL.size());
                    for (GeographyNodes.Node node : GeographyNodes.ALL) {
                        Item fragment = StudyboundRegistry.fragmentItem(node.id());
                        step = step.slot("#sb-" + node.id())
                                .filter(FilterUtil.custom(stack -> stack != null && stack.is(fragment)));
                    }
                    step.player();
                });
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
