package com.huziyang520.studybound.menu;

import com.huziyang520.studybound.Constants;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Supplier;

/** Menu types for the handbook container screens. */
public final class StudyboundMenus {

    private static final DeferredRegister<MenuType<?>> MENUS =
            DeferredRegister.create(Registries.MENU, Constants.MOD_ID);

    public static final Supplier<MenuType<HandbookMenu>> HANDBOOK = MENUS.register(
            "geography_handbook",
            () -> IMenuTypeExtension.create((containerId, inventory, data) -> new HandbookMenu(containerId, inventory)));

    private StudyboundMenus() {
    }

    public static void register(IEventBus eventBus) {
        MENUS.register(eventBus);
    }
}
