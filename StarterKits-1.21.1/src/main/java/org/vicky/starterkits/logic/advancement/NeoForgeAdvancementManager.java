package org.vicky.starterkits.logic.advancement;

import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.advancements.AdvancementProgress;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.PlayerAdvancements;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.server.ServerLifecycleHooks;
import org.vicky.core.starterkits.logic.achievement.PlatformAdvancement;
import org.vicky.core.starterkits.logic.achievement.PlatformAdvancementManager;
import org.vicky.core.starterkits.platform.ResourceId;
import org.vicky.core.starterkits.platform.player.PlatformPlayer;
import org.vicky.starterkits.platform.NeoForgePlayer;

import java.util.Optional;

public class NeoForgeAdvancementManager implements PlatformAdvancementManager {

    @Override
    public Optional<PlatformAdvancement> get(ResourceId id) {
        MinecraftServer server =
                ServerLifecycleHooks.getCurrentServer();

        if (server == null) {
            return Optional.empty();
        }

        AdvancementHolder advancement =
                server.getAdvancements()
                        .get(toMinecraftId(id));

        if (advancement == null) {
            return Optional.empty();
        }

        return Optional.of(
                new NeoForgeAdvancement(id)
        );
    }

    @Override
    public boolean isCompleted(
            PlatformPlayer player,
            PlatformAdvancement advancement
    ) {
        ServerPlayer serverPlayer = requireServerPlayer(player);

        AdvancementHolder nativeAdvancement =
                findNative(
                        serverPlayer.server,
                        advancement.id()
                );

        AdvancementProgress progress =
                serverPlayer.getAdvancements()
                        .getOrStartProgress(nativeAdvancement);

        return progress.isDone();
    }

    @Override
    public void grant(
            PlatformPlayer player,
            PlatformAdvancement advancement
    ) {
        ServerPlayer serverPlayer = requireServerPlayer(player);

        AdvancementHolder nativeAdvancement =
                findNative(
                        serverPlayer.server,
                        advancement.id()
                );

        PlayerAdvancements playerAdvancements =
                serverPlayer.getAdvancements();

        AdvancementProgress progress =
                playerAdvancements.getOrStartProgress(
                        nativeAdvancement
                );

        for (String criterion
                : progress.getRemainingCriteria()) {
            playerAdvancements.award(
                    nativeAdvancement,
                    criterion
            );
        }
    }

    @Override
    public void grantCriteria(
            PlatformPlayer player,
            PlatformAdvancement advancement,
            String criteria
    ) {
        ServerPlayer serverPlayer = requireServerPlayer(player);

        AdvancementHolder nativeAdvancement =
                findNative(
                        serverPlayer.server,
                        advancement.id()
                );

        PlayerAdvancements playerAdvancements =
                serverPlayer.getAdvancements();

        playerAdvancements.award(
                nativeAdvancement,
                criteria
        );

    }

    @Override
    public void revoke(
            PlatformPlayer player,
            PlatformAdvancement advancement
    ) {
        ServerPlayer serverPlayer = requireServerPlayer(player);

        AdvancementHolder nativeAdvancement =
                findNative(
                        serverPlayer.server,
                        advancement.id()
                );

        PlayerAdvancements playerAdvancements =
                serverPlayer.getAdvancements();

        AdvancementProgress progress =
                playerAdvancements.getOrStartProgress(
                        nativeAdvancement
                );

        for (String criterion : progress.getCompletedCriteria()) {
            playerAdvancements.revoke(
                    nativeAdvancement,
                    criterion
            );
        }
    }

    @Override
    public float getProgress(
            PlatformPlayer player,
            PlatformAdvancement advancement
    ) {
        ServerPlayer serverPlayer = requireServerPlayer(player);

        AdvancementHolder nativeAdvancement =
                findNative(
                        serverPlayer.server,
                        advancement.id()
                );

        AdvancementProgress progress =
                serverPlayer.getAdvancements()
                        .getOrStartProgress(nativeAdvancement);

        return progress.getPercent();
    }

    private static AdvancementHolder findNative(
            MinecraftServer server,
            ResourceId id
    ) {
        AdvancementHolder advancement =
                server.getAdvancements()
                        .get(toMinecraftId(id));

        if (advancement == null) {
            throw new IllegalStateException(
                    "Advancement is not loaded: " + id
            );
        }

        return advancement;
    }

    private static ServerPlayer requireServerPlayer(
            PlatformPlayer player
    ) {
        if (!(player instanceof NeoForgePlayer neoForgePlayer)) {
            throw new IllegalArgumentException(
                    "Expected NeoForgePlayer, got: "
                            + player.getClass().getName()
            );
        }

        Player nativePlayer = neoForgePlayer.delegate();

        if (!(nativePlayer instanceof ServerPlayer serverPlayer)) {
            throw new IllegalStateException(
                    "Advancements can only be modified "
                            + "for a server-side player"
            );
        }

        return serverPlayer;
    }

    private static ResourceLocation toMinecraftId(
            ResourceId id
    ) {
        return ResourceLocation.fromNamespaceAndPath(
                id.namespace(),
                id.path()
        );
    }
}
