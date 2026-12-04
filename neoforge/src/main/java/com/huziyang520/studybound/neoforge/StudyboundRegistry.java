package com.huziyang520.studybound.neoforge;

import com.huziyang520.studybound.Constants;
import com.huziyang520.studybound.GeographyNodes;
import com.huziyang520.studybound.neoforge.item.GeographyHandbookItem;
import com.huziyang520.studybound.neoforge.item.KnowledgeFragmentItem;
import com.huziyang520.keenlib.registry.KeenRegistry;
import com.huziyang520.keenlib.text.KeenText;
import net.minecraft.core.Holder;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Registers the geography handbook, one knowledge-fragment item per celestial body and the
 * geography creative tab. Each fragment item knows its node id directly (no deferred component),
 * so nothing touches an unbound registry value during mod construction.
 */
public final class StudyboundRegistry {

    private static final KeenRegistry REGISTRY = KeenRegistry.of(Constants.MOD_ID);

    public static Holder<Item> HANDBOOK;
    public static final Map<String, Holder<Item>> FRAGMENTS = new LinkedHashMap<>();

    private static boolean initialized;

    private StudyboundRegistry() {
    }

    public static void bind(Object eventBus) {
        REGISTRY.bind(eventBus);
    }

    public static void init() {
        if (initialized) {
            return;
        }
        initialized = true;

        HANDBOOK = REGISTRY.item("geography_handbook", props -> new GeographyHandbookItem(props.stacksTo(1)));

        for (GeographyNodes.Node node : GeographyNodes.ALL) {
            Holder<Item> fragment = REGISTRY.item("fragment_" + node.id(),
                    props -> new KnowledgeFragmentItem(props.stacksTo(64), node.id()));
            FRAGMENTS.put(node.id(), fragment);
        }

        REGISTRY.tab("geography",
                KeenText.trans("itemGroup.studybound.geography", "Studybound · Geography"),
                () -> new ItemStack(HANDBOOK.value()),
                output -> {
                    output.accept(new ItemStack(HANDBOOK.value()));
                    for (Holder<Item> fragment : FRAGMENTS.values()) {
                        output.accept(new ItemStack(fragment.value()));
                    }
                });

        Constants.LOG.info("Studybound registered {} geography fragments", FRAGMENTS.size());
    }

    public static Item fragmentItem(String node) {
        Holder<Item> holder = FRAGMENTS.get(node);
        return holder == null ? null : holder.value();
    }
}
