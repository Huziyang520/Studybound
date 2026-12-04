package com.huziyang520.studybound.neoforge.item;

import com.huziyang520.studybound.GeographyNodes;
import com.huziyang520.studybound.neoforge.StudyboundRegistry;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;

import java.util.function.Consumer;

/**
 * A single knowledge fragment. The celestial body it belongs to is stored in a data component so
 * one class backs every fragment item.
 */
public class KnowledgeFragmentItem extends Item {

    public KnowledgeFragmentItem(Properties properties) {
        super(properties);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display,
                                Consumer<Component> tooltip, TooltipFlag flag) {
        DataComponentType<String> type = StudyboundRegistry.FRAGMENT_NODE;
        String node = type == null ? null : stack.get(type);
        if (node != null) {
            tooltip.accept(Component.translatable(GeographyNodes.displayKey(node)).withStyle(ChatFormatting.AQUA));
        }
    }
}
