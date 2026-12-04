package com.huziyang520.studybound.neoforge.progress;

import com.huziyang520.studybound.Constants;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import java.util.ArrayList;
import java.util.LinkedHashSet;

/**
 * Per-player, server-authoritative set of unlocked geography nodes. Persisted with the player
 * (copy on death) and synced to the owning client.
 */
public final class GeographyProgress {

    public static final DeferredRegister<AttachmentType<?>> ATTACHMENTS =
            DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, Constants.MOD_ID);

    private static final MapCodec<LinkedHashSet<String>> MAP_CODEC =
            Codec.STRING.listOf().fieldOf("nodes")
                    .xmap(list -> new LinkedHashSet<>(list), set -> new ArrayList<>(set));

    private static final StreamCodec<RegistryFriendlyByteBuf, LinkedHashSet<String>> SYNC_CODEC =
            StreamCodec.of(
                    (buf, set) -> {
                        buf.writeVarInt(set.size());
                        for (String value : set) {
                            buf.writeUtf(value);
                        }
                    },
                    buf -> {
                        int size = buf.readVarInt();
                        LinkedHashSet<String> set = new LinkedHashSet<>();
                        for (int i = 0; i < size; i++) {
                            set.add(buf.readUtf());
                        }
                        return set;
                    });

    public static final DeferredHolder<AttachmentType<?>, AttachmentType<LinkedHashSet<String>>> UNLOCKED =
            ATTACHMENTS.register("geography_unlocked",
                    () -> AttachmentType.builder(() -> new LinkedHashSet<String>())
                            .serialize(MAP_CODEC)
                            .sync(SYNC_CODEC)
                            .copyOnDeath()
                            .build());

    private GeographyProgress() {
    }

    public static AttachmentType<LinkedHashSet<String>> type() {
        return UNLOCKED.get();
    }

    public static LinkedHashSet<String> get(Player player) {
        return player.getData(type());
    }

    public static boolean isUnlocked(Player player, String node) {
        return player.getData(type()).contains(node);
    }

    public static void unlock(ServerPlayer player, String node) {
        LinkedHashSet<String> current = new LinkedHashSet<>(player.getData(type()));
        if (current.add(node)) {
            player.setData(type(), current);
            player.syncData(type());
        }
    }
}
