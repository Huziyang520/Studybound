package com.huziyang520.studybound.neoforge;

import com.huziyang520.studybound.Constants;
import com.huziyang520.studybound.neoforge.loot.StudyboundLoot;
import com.huziyang520.studybound.neoforge.net.StudyboundNetwork;
import com.huziyang520.studybound.neoforge.progress.GeographyProgress;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;

@Mod(Constants.MOD_ID)
public final class StudyboundNeoForge {

    public StudyboundNeoForge(IEventBus eventBus, ModContainer container) {
        StudyboundRegistry.bind(eventBus);
        StudyboundRegistry.init();
        GeographyProgress.ATTACHMENTS.register(eventBus);
        StudyboundNetwork.register(eventBus);
        StudyboundLoot.init();
    }
}
