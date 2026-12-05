package com.huziyang520.studybound;

import com.huziyang520.studybound.loot.StudyboundLoot;
import com.huziyang520.studybound.menu.StudyboundMenus;
import com.huziyang520.studybound.net.StudyboundNetwork;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;

@Mod(Constants.MOD_ID)
public final class Studybound {

    public Studybound(IEventBus eventBus, ModContainer container) {
        StudyboundRegistry.bind(eventBus);
        StudyboundRegistry.init();
        StudyboundMenus.register(eventBus);
        StudyboundNetwork.register(eventBus);
        StudyboundLoot.init();
    }
}
