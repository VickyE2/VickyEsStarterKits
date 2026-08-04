package org.vicky.core.starterkits.commons;

import org.vicky.core.starterkits.platform.player.PlatformPlayer;

public interface PermissionProvider {
    boolean canUse(
            PlatformPlayer player,
            String permission
    );

}