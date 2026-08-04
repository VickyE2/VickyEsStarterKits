package org.vicky.core.starterkits.commons;

import org.vicky.core.starterkits.platform.player.PlatformPlayer;

public class DefaultPermissionProvider
        implements PermissionProvider {

    @Override
    public boolean canUse(
            PlatformPlayer player,
            String permission
    ) {
        return true;
    }
}