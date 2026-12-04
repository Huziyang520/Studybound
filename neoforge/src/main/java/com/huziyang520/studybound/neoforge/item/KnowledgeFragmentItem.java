package com.huziyang520.studybound.neoforge.item;

import com.huziyang520.studybound.GeographyNodes;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;

import java.util.function.Consumer;

/**
 * A single knowledge fragment. Every fragment item carries its celestial-body id directly, so the
 * node is known from the item instance without any data component.
 */
public class KnowledgeFragmentItem extends Item {

    private final String node;

    public KnowledgeFragmentItem(Properties properties, String node) {
        super(properties);
        this.node = node;
    }

    public String node() {
        return node;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display,
                                Consumer<Component> tooltip, TooltipFlag flag) {
        tooltip.accept(Component.translatable(GeographyNodes.displayKey(node)).withStyle(ChatFormatting.AQUA));
    }
}
