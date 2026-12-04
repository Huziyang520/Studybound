package com.huziyang520.studybound.neoforge.loot;

import com.huziyang520.studybound.Constants;
import com.huziyang520.studybound.GeographyNodes;
import com.huziyang520.studybound.neoforge.StudyboundRegistry;
import com.huziyang520.keenlib.loot.KeenLoot;
import net.minecraft.core.Holder;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;

/** Injects geography fragments into common structure chest loot tables through KeenLib. */
public final class StudyboundLoot {

    private static final String[] TABLES = {
            "chests/simple_dungeon",
            "chests/abandoned_mineshaft",
            "chests/desert_pyramid",
            "chests/jungle_temple",
            "chests/stronghold_library",
            "chests/ancient_city",
            "chests/pillager_outpost",
            "chests/shipwreck_treasure",
            "chests/village/village_plains_house"
    };

    private static final float CHANCE = 3.0F;

    private StudyboundLoot() {
    }

    public static void init() {
        for (String table : TABLES) {
            Identifier id = Identifier.fromNamespaceAndPath("minecraft", table);
            for (GeographyNodes.Node node : GeographyNodes.ALL) {
                Holder<Item> fragment = StudyboundRegistry.FRAGMENTS.get(node.id());
                if (fragment != null) {
                    KeenLoot.addChance(id, fragment, CHANCE, 1, 1);
                }
            }
        }
        Constants.LOG.info("Studybound injected geography fragments into {} loot tables", TABLES.length);
    }
}
