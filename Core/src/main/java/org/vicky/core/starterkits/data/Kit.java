package org.vicky.core.starterkits.data;

import org.jetbrains.annotations.Nullable;
import org.vicky.core.starterkits.PlatformStarterKits;
import org.vicky.core.starterkits.platform.item.data.SerializedItemStack;
import org.vicky.core.starterkits.platform.player.PlatformPlayer;

import java.time.LocalDateTime;
import java.util.List;

public class Kit {
    public String name;
    public String description;
    public List<SerializedItemStack> items;
    public LocalDateTime createdAt;
    public int textColor; // defaults to black since null int is 0...
    public int descriptionColor;
    public int weight;
    public List<String> requiredPermissions;
    public List<KitSlotable> slotables;
    @Nullable
    public Integer format = null;

    public static class KitSlotable {
        public String slot;  // e.g. "ring"
        public SerializedItemStack item;
    }

    public boolean canClaimKit(PlatformPlayer player) {
        if (requiredPermissions != null && !requiredPermissions.isEmpty()) {
            for (var perm : requiredPermissions) {
                if (!PlatformStarterKits.getInstance().permissions().canUse(player, perm)) {
                    return false;
                }
            }
        }
        return true;
    }
}
