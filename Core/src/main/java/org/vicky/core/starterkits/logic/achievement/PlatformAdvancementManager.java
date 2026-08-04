package org.vicky.core.starterkits.logic.achievement;

import org.vicky.core.starterkits.platform.ResourceId;
import org.vicky.core.starterkits.platform.player.PlatformPlayer;

import java.util.Optional;

public interface PlatformAdvancementManager {
    Optional<PlatformAdvancement> get(ResourceId id);

    boolean isCompleted(PlatformPlayer player, PlatformAdvancement advancement);

    void grant(PlatformPlayer player, PlatformAdvancement advancement);

    void grantCriteria(PlatformPlayer player, PlatformAdvancement advancement, String criteria);

    void revoke(PlatformPlayer player, PlatformAdvancement advancement);

    float getProgress(PlatformPlayer player, PlatformAdvancement advancement);
}